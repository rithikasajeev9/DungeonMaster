import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The whole playable surface of Dungeon Master: Emberfall.
 * State, turn-based combat, particles, input and all screen layouts live here.
 */
final class GamePanel extends JPanel implements MouseListener, MouseMotionListener, KeyListener {
    static final int W = 1280;
    static final int H = 800;

    static final int ST_TITLE = 0;
    static final int ST_CLASS = 1;
    static final int ST_FATE = 2;
    static final int ST_COMBAT = 3;
    static final int ST_VAULT = 4;
    static final int ST_REWARD = 5;
    static final int ST_VICTORY = 6;
    static final int ST_DEFEAT = 7;

    static final int PH_PLAYER = 0;
    static final int PH_PLAYER_ACT = 1;
    static final int PH_ENEMY_ACT = 2;
    static final int PH_VICTORY_WAIT = 3;

    static final int ACT_ATTACK = 0;
    static final int ACT_SKILL = 1;
    static final int ACT_GUARD = 2;
    static final int ACT_POTION = 3;

    static final int CARD_COMBAT = 0;
    static final int CARD_VAULT = 1;
    static final int CARD_BOSS = 2;

    static final int MAX_FLOOR = 3;
    static final Color[] NO_COLORS = {};

    final Random rng;
    Timer timer;

    int state = ST_TITLE;
    double stateTime = 0;
    double totalTime = 0;
    int mouseX = -999;
    int mouseY = -999;

    // class selection
    int selectedClass = 0;
    String nameInput = "";
    boolean nameFocused = true;

    // current run
    Hero hero;
    Realm realm;
    int floor = 1;
    int leftKind = CARD_COMBAT;
    int rightKind = CARD_VAULT;
    Enemy cardEnemy;
    VaultEvent vault;
    String fateTaunt = "";
    final List<Relic> rewardChoices = new ArrayList<>();

    // combat
    Enemy enemy;
    int combatPhase = PH_PLAYER;
    double combatTime = 0;
    int combatAction = -1;
    boolean impactDone = true;
    int pendingDmg = 0;
    boolean pendingCrit = false;
    int pendingHeal = 0;
    boolean guarding = false;
    boolean heroDead = false;
    double shake = 0;
    double victoryFxAcc = 0;

    // vault
    boolean vaultResolved = false;
    boolean vaultGood = false;
    String vaultOutcomeTitle = "";
    String vaultOutcomeBody = "";
    Color vaultOutcomeColor = GameArt.TEAL;

    // particles and floating text
    final ArrayList<Particle> ambient = new ArrayList<>();
    final ArrayList<Particle> fx = new ArrayList<>();
    final ArrayList<FloatText> floats = new ArrayList<>();
    double ambientAcc = 0;

    GamePanel() {
        this(new Random());
    }

    GamePanel(Random rng) {
        this.rng = rng;
        setPreferredSize(new Dimension(W, H));
        setBackground(GameArt.INK);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(this);
    }

    void start() {
        timer = new Timer(16, e -> {
            update(1.0 / 60.0);
            repaint();
        });
        timer.start();
        requestFocusInWindow();
    }

    // ------------------------------------------------------------------ state changes

    void openClassSelect() {
        if (hero != null) {
            nameInput = hero.name;
            selectedClass = hero.cls.id;
        }
        hero = null;
        enemy = null;
        realm = null;
        floor = 1;
        rewardChoices.clear();
        ambient.clear();
        fx.clear();
        floats.clear();
        ambientAcc = 0;
        shake = 0;
        guarding = false;
        heroDead = false;
        nameFocused = true;
        state = ST_CLASS;
        stateTime = 0;
    }

    void startRun() {
        String nm = nameInput.trim();
        if (nm.isEmpty()) {
            nm = "Wanderer";
        }
        nm = Character.toUpperCase(nm.charAt(0)) + nm.substring(1);
        hero = new Hero(nm, GameData.CLASSES[selectedClass]);
        realm = GameData.REALMS[rng.nextInt(GameData.REALMS.length)];
        floor = 1;
        fx.clear();
        floats.clear();
        ambient.clear();
        ambientAcc = 0;
        shake = 0;
        guardCleanup();
        prepareFate();
    }

    void guardCleanup() {
        guarding = false;
        heroDead = false;
        combatAction = -1;
        impactDone = true;
    }

    void prepareFate() {
        fx.clear();
        floats.clear();
        guarding = false;
        if (floor >= MAX_FLOOR) {
            cardEnemy = GameData.bossFor(realm);
            leftKind = CARD_BOSS;
            rightKind = -1;
            fateTaunt = "One wager remains. The Ember Crown is listening.";
        } else {
            cardEnemy = realm.enemyForFloor(rng, floor);
            vault = realm.vault;
            leftKind = CARD_COMBAT;
            rightKind = CARD_VAULT;
            fateTaunt = realm.randomTaunt(rng);
        }
        state = ST_FATE;
        stateTime = 0;
    }

    void chooseCard(int side) {
        if (state != ST_FATE) {
            return;
        }
        if (side == 0) {
            if (leftKind == CARD_VAULT) {
                startVault();
            } else {
                startCombat(cardEnemy);
            }
        } else if (side == 1 && rightKind == CARD_VAULT) {
            startVault();
        } else if (side == 1 && rightKind == CARD_COMBAT) {
            startCombat(cardEnemy);
        }
    }

    void startCombat(Enemy e) {
        enemy = e;
        enemy.turnCount = 0;
        enemy.hp = enemy.maxHp;
        enemy.displayHp = enemy.maxHp;
        enemy.prepareIntent(rng);
        hero.skill = hero.skillMax;
        guardCleanup();
        combatPhase = PH_PLAYER;
        combatTime = 0;
        victoryFxAcc = 0;
        shake = 0;
        fx.clear();
        floats.clear();
        state = ST_COMBAT;
        stateTime = 0;
    }

    double impactTime() {
        if (combatAction == ACT_ATTACK) {
            return 0.24;
        }
        if (combatAction == ACT_SKILL) {
            return 0.36;
        }
        if (combatAction == ACT_GUARD) {
            return 0.16;
        }
        return 0.2;
    }

    double actionDuration() {
        if (combatAction == ACT_ATTACK) {
            return 0.62;
        }
        if (combatAction == ACT_SKILL) {
            return 0.82;
        }
        if (combatAction == ACT_GUARD) {
            return 0.52;
        }
        return 0.56;
    }

    void playerAction(int act) {
        if (state != ST_COMBAT || combatPhase != PH_PLAYER || heroDead) {
            return;
        }
        if (act == ACT_SKILL && hero.skill <= 0) {
            return;
        }
        if (act == ACT_POTION && (hero.potions <= 0 || hero.health >= hero.maxHealth)) {
            return;
        }
        combatAction = act;
        combatPhase = PH_PLAYER_ACT;
        combatTime = 0;
        impactDone = false;
        pendingDmg = 0;
        pendingCrit = false;
        pendingHeal = 0;
        if (act == ACT_ATTACK) {
            int base = hero.rollAttack(rng);
            pendingCrit = rng.nextDouble() < hero.attackCritChance();
            pendingDmg = pendingCrit ? (int) Math.round(base * 1.6) : base;
            pendingHeal = hero.attackHeal;
        } else if (act == ACT_SKILL) {
            hero.skill--;
            int base = hero.rollSkill(rng);
            pendingCrit = rng.nextDouble() < hero.skillCritChance();
            pendingDmg = pendingCrit ? (int) Math.round(base * 1.6) : base;
            pendingHeal = hero.skillHeal;
        } else if (act == ACT_GUARD) {
            guarding = true;
            pendingHeal = hero.guardHeal;
        } else {
            pendingHeal = Math.min(hero.potionHeal(), hero.maxHealth - hero.health);
            hero.potions--;
        }
    }

    void resolvePlayerImpact() {
        double ex = 948;
        double ey = 438;
        if (combatAction == ACT_ATTACK || combatAction == ACT_SKILL) {
            boolean skill = combatAction == ACT_SKILL;
            enemy.hp = Math.max(0, enemy.hp - pendingDmg);
            hero.score += pendingDmg;
            Color main = skill ? hero.cls.glow : Color.WHITE;
            burst(ex, ey, pendingCrit ? 32 : 18,
                new Color[] {main, hero.cls.color, GameArt.GOLD_LIGHT, GameArt.CRIMSON},
                120, pendingCrit ? 430 : 330, 0.62, 280, 2, 7, 1);
            addFloat(ex + rng.nextInt(60) - 30, ey - 56, String.valueOf(pendingDmg),
                pendingCrit ? GameArt.GOLD_LIGHT : GameArt.CREAM, pendingCrit ? 58 : 46, 1.05, -72);
            if (pendingCrit) {
                addFloat(ex + rng.nextInt(40) - 20, ey - 104, "CRITICAL!", GameArt.GOLD_LIGHT, 24, 1.15, -36);
                shake = Math.max(shake, 11);
            } else {
                shake = Math.max(shake, 5);
            }
            if (pendingHeal > 0) {
                int got = hero.heal(pendingHeal);
                if (got > 0) {
                    addFloat(276, 376, "+" + got, new Color(124, 242, 164), 28, 1.0, -46);
                }
            }
            if (enemy.hp <= 0) {
                hero.enemiesSlain++;
                burst(ex, ey - 10, 44, new Color[] {enemy.glow, enemy.b, GameArt.GOLD_LIGHT, Color.WHITE},
                    70, 390, 0.95, 140, 2, 7, 1);
                burst(ex, ey - 10, 16, new Color[] {enemy.a, enemy.b}, 30, 150, 1.2, -30, 3, 8, 2);
            }
        } else if (combatAction == ACT_GUARD) {
            if (pendingHeal > 0) {
                int got = hero.heal(pendingHeal);
                if (got > 0) {
                    addFloat(276, 376, "+" + got, new Color(124, 242, 164), 26, 0.95, -42);
                }
            }
            addFloat(276, 356, "GUARD", hero.cls.glow, 26, 0.9, -36);
            burst(276, 442, 16, new Color[] {hero.cls.glow, hero.cls.color, Color.WHITE}, 50, 170, 0.55, 0, 2, 5, 0);
        } else {
            int got = hero.heal(pendingHeal);
            addFloat(276, 376, "+" + got, new Color(124, 242, 164), 34, 1.05, -50);
            burst(276, 438, 22, new Color[] {new Color(124, 242, 164), GameArt.GOLD_LIGHT, GameArt.TEAL},
                40, 180, 0.85, -40, 2, 5, 2);
        }
    }

    void resolveEnemyImpact() {
        boolean blocked = guarding;
        int dmg = enemy.nextDamage;
        if (blocked) {
            dmg = (int) Math.round(dmg * (1.0 - hero.guardPct()));
            if (hero.guardHeal > 0) {
                int got = hero.heal(hero.guardHeal);
                if (got > 0) {
                    addFloat(306, 360, "+" + got, new Color(124, 242, 164), 24, 0.95, -40);
                }
            }
        }
        guarding = false;
        int next = hero.health - dmg;
        if (next <= 0 && hero.phoenixFeather && !hero.phoenixUsed) {
            hero.phoenixUsed = true;
            next = Math.max(1, (int) Math.round(hero.maxHealth * 0.25));
            addFloat(276, 300, "PHOENIX FEATHER", GameArt.GOLD_LIGHT, 25, 1.45, -28);
            burst(276, 428, 36, new Color[] {GameArt.GOLD, GameArt.ROSE, GameArt.GOLD_LIGHT, Color.WHITE},
                80, 360, 0.95, 80, 2, 6, 1);
            shake = Math.max(shake, 10);
        }
        hero.health = Math.max(0, next);
        Color hitCol = enemy.nextHeavy ? GameArt.CRIMSON : GameArt.ROSE;
        burst(276, 430, enemy.nextHeavy ? 28 : 16, new Color[] {hitCol, GameArt.GOLD_LIGHT, Color.WHITE},
            90, enemy.nextHeavy ? 420 : 300, 0.62, 300, 2, 6, 1);
        addFloat(276 + rng.nextInt(40) - 20, 392, "-" + dmg, enemy.nextHeavy ? GameArt.CRIMSON : GameArt.ROSE,
            enemy.nextHeavy ? 52 : 42, 1.05, -64);
        if (blocked) {
            addFloat(276, 334, "BLOCKED " + hero.guardPercent() + "%", hero.cls.glow, 20, 1.0, -30);
        }
        if (enemy.nextHeavy) {
            addFloat(276, 300, "HEAVY HIT", GameArt.GOLD_LIGHT, 19, 1.1, -22);
        }
        shake = Math.max(shake, enemy.nextHeavy ? 14 : 8);
        if (hero.health <= 0) {
            heroDead = true;
        }
    }

    void updateCombat(double dt) {
        if (combatPhase == PH_PLAYER_ACT) {
            combatTime += dt;
            if (!impactDone && combatTime >= impactTime()) {
                impactDone = true;
                resolvePlayerImpact();
            }
            if (combatTime >= actionDuration()) {
                if (enemy.hp <= 0) {
                    combatPhase = PH_VICTORY_WAIT;
                    combatTime = 0;
                    combatAction = -1;
                    victoryFxAcc = 0;
                } else {
                    combatPhase = PH_ENEMY_ACT;
                    combatTime = 0;
                    impactDone = false;
                    combatAction = -1;
                }
            }
        } else if (combatPhase == PH_ENEMY_ACT) {
            combatTime += dt;
            if (!impactDone && combatTime >= 0.36) {
                impactDone = true;
                resolveEnemyImpact();
            }
            if (combatTime >= 0.86) {
                if (heroDead) {
                    enterDefeat();
                } else {
                    enemy.turnCount++;
                    enemy.prepareIntent(rng);
                    combatPhase = PH_PLAYER;
                    combatTime = 0;
                    impactDone = true;
                    combatAction = -1;
                }
            }
        } else if (combatPhase == PH_VICTORY_WAIT) {
            combatTime += dt;
            victoryFxAcc += dt;
            while (victoryFxAcc > 0.085 && combatTime < 0.86) {
                victoryFxAcc -= 0.085;
                burst(948 + rng.nextInt(150) - 75, 420 + rng.nextInt(140) - 70, 4,
                    new Color[] {enemy.glow, enemy.b, GameArt.GOLD_LIGHT}, 30, 150, 0.85, -40, 2, 5, 2);
            }
            if (combatTime >= 1.05) {
                afterCombatVictory();
            }
        }
    }

    void afterCombatVictory() {
        if (enemy.boss) {
            hero.score += 250;
            ambient.clear();
            fx.clear();
            floats.clear();
            state = ST_VICTORY;
            stateTime = 0;
        } else {
            hero.score += 45 + floor * 15;
            openReward();
        }
    }

    void openReward() {
        rewardChoices.clear();
        rewardChoices.addAll(GameData.rewardChoices(rng, hero));
        fx.clear();
        floats.clear();
        shake = 0;
        state = ST_REWARD;
        stateTime = 0;
    }

    void chooseReward(int index) {
        if (state != ST_REWARD || index < 0 || index >= rewardChoices.size()) {
            return;
        }
        hero.gainRelic(rewardChoices.get(index));
        floor++;
        prepareFate();
    }

    void startVault() {
        vaultResolved = false;
        vaultGood = false;
        vaultOutcomeTitle = "";
        vaultOutcomeBody = "";
        fx.clear();
        floats.clear();
        shake = 0;
        state = ST_VAULT;
        stateTime = 0;
    }

    void vaultChoice(int choice) {
        if (state != ST_VAULT || vaultResolved) {
            return;
        }
        vaultResolved = true;
        if (choice == 0) {
            if (rng.nextDouble() < 0.62) {
                vaultGood = true;
                hero.maxHealth += 12;
                hero.heal(25);
                hero.score += 35;
                hero.vaultsOpened++;
                vaultOutcomeColor = GameArt.TEAL;
                vaultOutcomeTitle = "The treasure accepts you.";
                vaultOutcomeBody = "Warm light pours through your veins. Maximum health rises by 12, and your wounds close.";
                burst(330, 440, 40, new Color[] {GameArt.TEAL, GameArt.GOLD, GameArt.GOLD_LIGHT, Color.WHITE},
                    60, 310, 1.0, -40, 2, 6, 2);
            } else {
                vaultGood = false;
                int dmg = 10 + rng.nextInt(7);
                int before = hero.health;
                hero.health = Math.max(1, hero.health - dmg);
                int real = before - hero.health;
                vaultOutcomeColor = GameArt.GOLD_LIGHT;
                vaultOutcomeTitle = "A hidden glyph snaps shut!";
                vaultOutcomeBody = "Teeth of light bite your hand. You wrench free and lose " + real
                    + " health. The treasure crumbles to ash.";
                burst(330, 440, 28, new Color[] {GameArt.CRIMSON, GameArt.ROSE, GameArt.GOLD_LIGHT},
                    80, 330, 0.72, 260, 2, 6, 1);
                shake = 8;
            }
        } else {
            vaultGood = true;
            hero.vaultsOpened++;
            hero.score += 15;
            vaultOutcomeColor = GameArt.GOLD_LIGHT;
            vaultOutcomeTitle = "You leave it untouched.";
            if (hero.health >= hero.maxHealth) {
                hero.maxHealth += 6;
                hero.heal(6);
                vaultOutcomeBody = "You step back from temptation. A hidden rune rewards your restraint: +6 maximum health.";
            } else {
                int got = hero.heal(14);
                vaultOutcomeBody = "You step back from temptation. A hidden rune of mercy mends " + got + " health.";
            }
            burst(330, 440, 20, new Color[] {GameArt.TEAL, GameArt.GOLD_LIGHT, Color.WHITE},
                40, 180, 0.9, -30, 2, 5, 2);
        }
    }

    void continueVault() {
        if (state == ST_VAULT && vaultResolved) {
            floor++;
            prepareFate();
        }
    }

    void enterDefeat() {
        ambient.clear();
        fx.clear();
        floats.clear();
        ambientAcc = 0;
        shake = 0;
        state = ST_DEFEAT;
        stateTime = 0;
    }

    // ------------------------------------------------------------------ update loop

    void update(double dt) {
        totalTime += dt;
        stateTime += dt;
        updateParticles(dt);
        if (shake > 0) {
            shake = Math.max(0, shake - dt * 42);
        }
        if (hero != null) {
            hero.displayHealth += (hero.health - hero.displayHealth) * Math.min(1, dt * 7);
        }
        if (enemy != null) {
            enemy.displayHp += (enemy.hp - enemy.displayHp) * Math.min(1, dt * 7);
        }
        if (state == ST_COMBAT) {
            updateCombat(dt);
        }
        ambientAcc += dt;
        double interval = state == ST_VICTORY ? 0.032 : 0.06;
        while (ambientAcc > interval) {
            ambientAcc -= interval;
            spawnAmbient();
        }
        if (ambient.size() > 150) {
            ambient.remove(0);
        }
    }

    void updateParticles(double dt) {
        for (int i = ambient.size() - 1; i >= 0; i--) {
            Particle p = ambient.get(i);
            p.life -= dt;
            if (p.life <= 0) {
                ambient.remove(i);
                continue;
            }
            p.vy += p.gravity * dt;
            p.vx += sin(p.life * 2.1 + p.seed) * p.wobble * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
        }
        for (int i = fx.size() - 1; i >= 0; i--) {
            Particle p = fx.get(i);
            p.life -= dt;
            if (p.life <= 0) {
                fx.remove(i);
                continue;
            }
            p.vy += p.gravity * dt;
            p.vx *= Math.max(0, 1 - p.drag * dt);
            p.vy *= Math.max(0, 1 - p.drag * dt);
            p.x += p.vx * dt;
            p.y += p.vy * dt;
        }
        for (int i = floats.size() - 1; i >= 0; i--) {
            FloatText f = floats.get(i);
            f.life -= dt;
            f.y += f.vy * dt;
            f.vy += 26 * dt;
            if (f.life <= 0) {
                floats.remove(i);
            }
        }
    }

    static double sin(double x) {
        return Math.sin(x);
    }

    static double cos(double x) {
        return Math.cos(x);
    }

    void spawnAmbient() {
        Color c;
        double x;
        double y;
        double vx;
        double vy;
        double life;
        double size;
        double gravity;
        double wobble = 14;
        int kind = 2;
        if (state == ST_VICTORY) {
            x = rng.nextDouble() * W;
            y = 150 + rng.nextDouble() * 660;
            vx = (rng.nextDouble() - 0.5) * 30;
            vy = -(30 + rng.nextDouble() * 80);
            life = 4 + rng.nextDouble() * 4;
            size = 1.6 + rng.nextDouble() * 2.6;
            gravity = -8;
            Color[] cols = {GameArt.GOLD, GameArt.GOLD_LIGHT, GameArt.ROSE, GameArt.TEAL, new Color(255, 244, 220)};
            c = cols[rng.nextInt(cols.length)];
        } else if (state == ST_DEFEAT) {
            x = rng.nextDouble() * W;
            y = -20 + rng.nextDouble() * 160;
            vx = (rng.nextDouble() - 0.5) * 18;
            vy = 12 + rng.nextDouble() * 26;
            life = 7 + rng.nextDouble() * 5;
            size = 1.0 + rng.nextDouble() * 1.8;
            gravity = 2;
            wobble = 20;
            c = new Color(126, 142, 180);
            kind = 0;
        } else {
            x = rng.nextDouble() * W;
            y = 690 + rng.nextDouble() * 120;
            vx = (rng.nextDouble() - 0.5) * 30;
            vy = -(24 + rng.nextDouble() * 56);
            life = 5 + rng.nextDouble() * 4;
            size = 1.2 + rng.nextDouble() * 2.2;
            gravity = -10;
            if (state == ST_TITLE) {
                Color[] cols = {new Color(255, 168, 92), GameArt.GOLD, GameArt.ROSE, new Color(255, 206, 140)};
                c = cols[rng.nextInt(cols.length)];
            } else {
                Realm r = realm != null ? realm : GameData.REALMS[0];
                int pick = rng.nextInt(4);
                c = pick == 0 ? r.accent : pick == 1 ? GameArt.GOLD : pick == 2 ? r.accent2 : r.fog;
                if (r.style == 3) {
                    size = 1.4 + rng.nextDouble() * 2.4;
                    vy = -(10 + rng.nextDouble() * 36);
                    wobble = 26;
                    c = pick % 2 == 0 ? new Color(206, 236, 255) : new Color(130, 224, 255);
                }
            }
        }
        Particle p = new Particle();
        p.x = x;
        p.y = y;
        p.vx = vx;
        p.vy = vy;
        p.life = life;
        p.maxLife = life;
        p.size = size;
        p.color = c;
        p.kind = kind;
        p.gravity = gravity;
        p.wobble = wobble;
        p.seed = rng.nextDouble() * 10;
        ambient.add(p);
    }

    void burst(double x, double y, int count, Color[] colors, double speedMin, double speedMax,
               double lifeBase, double gravity, double sizeMin, double sizeMax, int kind) {
        for (int i = 0; i < count; i++) {
            double ang = rng.nextDouble() * Math.PI * 2;
            double sp = speedMin + rng.nextDouble() * (speedMax - speedMin);
            Particle p = new Particle();
            p.x = x + (rng.nextDouble() - 0.5) * 14;
            p.y = y + (rng.nextDouble() - 0.5) * 14;
            p.vx = cos(ang) * sp;
            p.vy = sin(ang) * sp - (kind == 2 ? 30 : 0);
            p.maxLife = lifeBase + rng.nextDouble() * 0.35;
            p.life = p.maxLife;
            p.size = sizeMin + rng.nextDouble() * (sizeMax - sizeMin);
            p.color = colors[rng.nextInt(colors.length)];
            p.kind = kind;
            p.gravity = gravity;
            p.drag = kind == 1 ? 2.0 : 1.2;
            p.wobble = 0;
            p.seed = rng.nextDouble() * 10;
            fx.add(p);
        }
    }

    void addFloat(double x, double y, String text, Color color, double size, double life, double vy) {
        FloatText f = new FloatText();
        f.x = x;
        f.y = y;
        f.text = text;
        f.color = color;
        f.size = size;
        f.life = life;
        f.maxLife = life;
        f.vy = vy;
        floats.add(f);
    }

    // ------------------------------------------------------------------ input

    void setMouse(MouseEvent e) {
        double s = Math.min(getWidth() / (double) W, getHeight() / (double) H);
        double ox = (getWidth() - W * s) / 2.0;
        double oy = (getHeight() - H * s) / 2.0;
        mouseX = (int) Math.round((e.getX() - ox) / s);
        mouseY = (int) Math.round((e.getY() - oy) / s);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        setMouse(e);
        if (SwingUtilities.isLeftMouseButton(e)) {
            handleClick(mouseX, mouseY);
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        setMouse(e);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        setMouse(e);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
        mouseX = -999;
        mouseY = -999;
    }

    void handleClick(int x, int y) {
        if (state == ST_TITLE) {
            if (in(titleStartRect(), x, y)) {
                openClassSelect();
            } else if (in(titleQuitRect(), x, y)) {
                System.exit(0);
            }
        } else if (state == ST_CLASS) {
            if (in(classCardRect(0), x, y) || in(classCardRect(1), x, y) || in(classCardRect(2), x, y)) {
                for (int i = 0; i < 3; i++) {
                    if (in(classCardRect(i), x, y)) {
                        selectedClass = i;
                    }
                }
                nameFocused = false;
            } else if (in(nameBoxRect(), x, y)) {
                nameFocused = true;
            } else if (in(classStartRect(), x, y)) {
                nameFocused = false;
                startRun();
            } else {
                nameFocused = false;
            }
        } else if (state == ST_FATE) {
            if (in(fateCardRect(0), x, y)) {
                chooseCard(0);
            } else if (rightKind >= 0 && in(fateCardRect(1), x, y)) {
                chooseCard(1);
            }
        } else if (state == ST_COMBAT) {
            if (combatPhase != PH_PLAYER) {
                return;
            }
            for (int i = 0; i < 4; i++) {
                if (in(actionRect(i), x, y)) {
                    playerAction(i);
                    return;
                }
            }
        } else if (state == ST_VAULT) {
            if (!vaultResolved) {
                if (in(vaultTakeRect(), x, y)) {
                    vaultChoice(0);
                } else if (in(vaultLeaveRect(), x, y)) {
                    vaultChoice(1);
                }
            } else if (in(vaultContinueRect(), x, y)) {
                continueVault();
            }
        } else if (state == ST_REWARD) {
            for (int i = 0; i < rewardChoices.size(); i++) {
                if (in(rewardRect(i), x, y)) {
                    chooseReward(i);
                    return;
                }
            }
        } else if (state == ST_VICTORY || state == ST_DEFEAT) {
            if (in(endingPrimaryRect(), x, y)) {
                openClassSelect();
            } else if (in(endingQuitRect(), x, y)) {
                System.exit(0);
            }
        }
    }

    static boolean in(Rectangle2D r, int x, int y) {
        return r.contains(x, y);
    }

    static int digitOf(KeyEvent e) {
        int c = e.getKeyCode();
        if (c >= KeyEvent.VK_1 && c <= KeyEvent.VK_9) {
            return c - KeyEvent.VK_0;
        }
        if (c >= KeyEvent.VK_NUMPAD1 && c <= KeyEvent.VK_NUMPAD9) {
            return c - KeyEvent.VK_NUMPAD0;
        }
        return -1;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        int digit = digitOf(e);
        if (state == ST_CLASS) {
            if (code == KeyEvent.VK_ENTER) {
                startRun();
            } else if (code == KeyEvent.VK_BACK_SPACE && nameFocused) {
                if (!nameInput.isEmpty()) {
                    nameInput = nameInput.substring(0, nameInput.length() - 1);
                }
            } else if (digit >= 1 && digit <= 3) {
                selectedClass = digit - 1;
                nameFocused = false;
            }
        } else if (state == ST_TITLE) {
            if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                openClassSelect();
            }
        } else if (state == ST_FATE) {
            if (digit == 1) {
                chooseCard(0);
            } else if (digit == 2 && rightKind >= 0) {
                chooseCard(1);
            } else if (leftKind == CARD_BOSS && code == KeyEvent.VK_ENTER) {
                chooseCard(0);
            }
        } else if (state == ST_COMBAT) {
            if (digit >= 1 && digit <= 4) {
                playerAction(digit - 1);
            }
        } else if (state == ST_VAULT) {
            if (!vaultResolved) {
                if (digit == 1) {
                    vaultChoice(0);
                } else if (digit == 2) {
                    vaultChoice(1);
                }
            } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                continueVault();
            }
        } else if (state == ST_REWARD) {
            if (digit >= 1 && digit <= rewardChoices.size()) {
                chooseReward(digit - 1);
            }
        } else if (state == ST_VICTORY || state == ST_DEFEAT) {
            if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                openClassSelect();
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
        if (state != ST_CLASS || !nameFocused) {
            return;
        }
        char c = e.getKeyChar();
        if (c < 32 || c == 127 || c == '\n' || c == '\r') {
            return;
        }
        if (!(Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '\'')) {
            return;
        }
        if (nameInput.length() >= 14) {
            return;
        }
        if (c == ' ' && nameInput.isEmpty()) {
            return;
        }
        nameInput += c;
    }

    // ------------------------------------------------------------------ hit rectangles

    Rectangle2D.Double titleStartRect() {
        return new Rectangle2D.Double(445, 544, 390, 66);
    }

    Rectangle2D.Double titleQuitRect() {
        return new Rectangle2D.Double(560, 716, 160, 34);
    }

    Rectangle2D.Double classCardRect(int i) {
        return new Rectangle2D.Double(104 + i * 364, 142, 344, 492);
    }

    Rectangle2D.Double nameBoxRect() {
        return new Rectangle2D.Double(104, 670, 456, 62);
    }

    Rectangle2D.Double classStartRect() {
        return new Rectangle2D.Double(720, 670, 456, 62);
    }

    Rectangle2D.Double fateCardRect(int i) {
        if (leftKind == CARD_BOSS) {
            return new Rectangle2D.Double(430, 214, 420, 472);
        }
        return new Rectangle2D.Double(i == 0 ? 250 : 658, 214, 372, 472);
    }

    Rectangle2D.Double rewardRect(int i) {
        return new Rectangle2D.Double(166 + i * 326, 242, 296, 432);
    }

    Rectangle2D.Double[] actionRects() {
        return new Rectangle2D.Double[] {
            new Rectangle2D.Double(131, 686, 274, 78), new Rectangle2D.Double(419, 686, 274, 78),
            new Rectangle2D.Double(707, 686, 214, 78), new Rectangle2D.Double(935, 686, 214, 78)
        };
    }

    Rectangle2D.Double actionRect(int i) {
        return actionRects()[i];
    }

    Rectangle2D.Double vaultTakeRect() {
        return new Rectangle2D.Double(648, 424, 520, 76);
    }

    Rectangle2D.Double vaultLeaveRect() {
        return new Rectangle2D.Double(648, 514, 520, 76);
    }

    Rectangle2D.Double vaultContinueRect() {
        return new Rectangle2D.Double(816, 568, 336, 64);
    }

    Rectangle2D.Double endingPrimaryRect() {
        return new Rectangle2D.Double(456, 600, 368, 64);
    }

    Rectangle2D.Double endingQuitRect() {
        return new Rectangle2D.Double(560, 690, 160, 32);
    }

    boolean hover(Rectangle2D r) {
        return r.contains(mouseX, mouseY);
    }

    // ------------------------------------------------------------------ painting core

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        int w = getWidth();
        int h = getHeight();
        g.setColor(GameArt.INK);
        g.fillRect(0, 0, w, h);
        if (w <= 0 || h <= 0) {
            return;
        }
        double s = Math.min(w / (double) W, h / (double) H);
        double ox = (w - W * s) / 2.0;
        double oy = (h - H * s) / 2.0;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(ox, oy);
        g2.scale(s, s);
        g2.clip(new Rectangle2D.Double(0, 0, W, H));
        paintGame(g2);
        g2.dispose();
    }

    void paintGame(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        double sx = 0;
        double sy = 0;
        if (state == ST_COMBAT && shake > 0.2) {
            sx = sin(totalTime * 91.7) * shake * 0.8;
            sy = cos(totalTime * 77.3) * shake * 0.55;
        }
        Graphics2D gc = (Graphics2D) g.create();
        gc.translate(sx, sy);
        if (state == ST_TITLE) {
            paintTitle(gc);
        } else if (state == ST_CLASS) {
            paintClassSelect(gc);
        } else if (state == ST_FATE) {
            paintFate(gc);
        } else if (state == ST_COMBAT) {
            paintCombat(gc);
        } else if (state == ST_VAULT) {
            paintVault(gc);
        } else if (state == ST_REWARD) {
            paintReward(gc);
        } else if (state == ST_VICTORY) {
            paintVictory(gc);
        } else {
            paintDefeat(gc);
        }
        gc.translate(-sx, -sy);
        drawFx(gc);
        gc.dispose();
    }

    void paintTitle(Graphics2D g) {
        GameArt.drawTitleScene(g, totalTime);
        drawAmbient(g);
        double breathe = 0.5 + 0.5 * sin(totalTime * 1.2);
        GameArt.glow(g, 640, 352, 450, new Color(255, 170, 90), 0.18 + 0.05 * breathe);
        Font logoFont = GameArt.display(90, Font.BOLD);
        GameArt.gradientText(g, "DUNGEON MASTER", 640, 388, logoFont,
            new GradientPaint(0, 306, new Color(255, 246, 218), 0, 394, new Color(246, 158, 76)), true);
        Font subFont = GameArt.display(30, Font.BOLD);
        GameArt.spaced(g, "EMBERFALL", 640, 438, subFont, 15f, new Color(255, 224, 174), 1, true);
        float sw = GameArt.spacedWidth("EMBERFALL", subFont, 15f);
        g.setColor(GameArt.alpha(GameArt.GOLD, 0.45));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new Line2D.Double(640 - sw / 2 - 150, 427, 640 - sw / 2 - 32, 427));
        g.draw(new Line2D.Double(640 + sw / 2 + 32, 427, 640 + sw / 2 + 150, 427));
        GameArt.drawStarIcon(g, 640 - sw / 2 - 160, 427, 7, GameArt.GOLD);
        GameArt.drawStarIcon(g, 640 + sw / 2 + 160, 427, 7, GameArt.GOLD);
        GameArt.text(g, "A hand-drawn roguelike of fate, fire and nerve.", 640, 482,
            GameArt.display(18, Font.ITALIC), new Color(226, 216, 238, 225), 1, true);
        drawCta(g, 445, 544, 390, 66, "BEGIN EXPEDITION", GameArt.GOLD, hover(titleStartRect()), true, totalTime);
        GameArt.spaced(g, "3 FLOORS  ·  FATE CARDS  ·  RELIC BOONS  ·  TURN-BASED COMBAT", 640, 670,
            GameArt.sans(11.5f, Font.BOLD), 2.4f, new Color(232, 222, 242, 155), 1, false);
        boolean qh = hover(titleQuitRect());
        GameArt.text(g, "Leave the dungeon", 640, 739, GameArt.sans(13, Font.PLAIN),
            qh ? GameArt.GOLD_LIGHT : new Color(210, 200, 220, 135), 1, false);
        if (qh) {
            g.setColor(GameArt.alpha(GameArt.GOLD_LIGHT, 0.7));
            g.setStroke(new BasicStroke(1f));
            g.draw(new Line2D.Double(582, 746, 698, 746));
        }
    }

    float textWidth(Graphics2D g, String s, Font f) {
        g.setFont(f);
        return g.getFontMetrics().stringWidth(s);
    }

    void paintClassSelect(Graphics2D g) {
        GameArt.drawRealm(g, GameData.REALMS[0], totalTime);
        GameArt.dim(g, 0.5);
        drawAmbient(g);
        GameArt.spaced(g, "CHOOSE YOUR SOUL", 640, 56, GameArt.sans(12, Font.BOLD), 4f, GameArt.GOLD, 1, true);
        GameArt.text(g, "Who dares enter?", 640, 108, GameArt.display(44, Font.BOLD), GameArt.CREAM, 1, true);
        for (int i = 0; i < 3; i++) {
            drawClassCard(g, i);
        }
        boolean nf = nameFocused;
        boolean nh = hover(nameBoxRect());
        Color accent = GameData.CLASSES[selectedClass].color;
        if (nf) {
            GameArt.glow(g, 332, 701, 290, accent, 0.18);
        }
        GameArt.fillRound(g, 104, 670, 456, 62, 18,
            GameArt.vgrad(0, 670, 0, 732, new Color(18, 16, 38, 242), new Color(10, 9, 24, 246)));
        GameArt.strokeRound(g, 104, 670, 456, 62, 18,
            nf ? GameArt.mix(accent, Color.WHITE, 0.25) : GameArt.alpha(GameArt.GOLD, nh ? 0.65 : 0.32), nf ? 2.4 : 1.6);
        GameArt.spaced(g, "NAME", 128, 660, GameArt.sans(10, Font.BOLD), 2.2f,
            nf ? GameArt.GOLD : GameArt.alpha(GameArt.GOLD, 0.6), 0, false);
        boolean empty = nameInput.isEmpty();
        String shown = empty ? "Wanderer" : nameInput;
        Font nfont = empty ? GameArt.sans(23, Font.ITALIC) : GameArt.sans(23, Font.BOLD);
        Color ncol = empty ? new Color(190, 184, 214, 100) : GameArt.CREAM;
        Path2D pen = new Path2D.Double();
        pen.moveTo(124, 708); pen.lineTo(138, 694); pen.lineTo(142, 700); pen.lineTo(128, 713); pen.lineTo(122, 714); pen.closePath();
        g.setColor(nf ? GameArt.GOLD : GameArt.alpha(GameArt.GOLD, 0.6));
        g.fill(pen);
        GameArt.text(g, shown, 154, 710, nfont, ncol, 0, false);
        if (nf && ((int) (totalTime * 1.8) % 2 == 0)) {
            float cx = 154 + textWidth(g, shown, nfont) + 4;
            g.setColor(GameArt.GOLD_LIGHT);
            g.setStroke(new BasicStroke(2f));
            g.draw(new Line2D.Double(cx, 691, cx, 715));
        }
        drawCta(g, 720, 670, 456, 62, "ENTER THE DUNGEON", GameArt.GOLD, hover(classStartRect()), true, totalTime);
        GameArt.text(g, "Click a calling to choose it. Press Enter to begin.", 640, 766,
            GameArt.sans(12.5f, Font.PLAIN), new Color(214, 206, 230, 145), 1, false);
    }

    void drawClassCard(Graphics2D g, int i) {
        HeroClass hc = GameData.CLASSES[i];
        boolean sel = selectedClass == i;
        boolean hov = hover(classCardRect(i));
        double lift = sel ? -12 : hov ? -6 : 0;
        double x = 104 + i * 364;
        double y = 142 + lift;
        double w = 344;
        double h = 492;
        if (sel || hov) {
            GameArt.glow(g, x + w / 2, y + h / 2 + 20, 330, hc.color, sel ? 0.28 : 0.16);
        }
        g.setPaint(GameArt.vgrad(x, y, x, y + h, GameArt.mix(hc.dark, new Color(20, 18, 40), 0.55), new Color(10, 9, 22)));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 26, 26));
        g.setColor(sel ? hc.color : GameArt.alpha(GameArt.GOLD, hov ? 0.6 : 0.26));
        g.setStroke(new BasicStroke(sel ? 3f : 1.6f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 26, 26));

        double px = x + 22;
        double py = y + 18;
        double pw = w - 44;
        double ph = 218;
        Graphics2D c = (Graphics2D) g.create();
        RoundRectangle2D clip = new RoundRectangle2D.Double(px, py, pw, ph, 84, 84);
        c.clip(clip);
        c.setPaint(GameArt.vgrad(px, py, px, py + ph, GameArt.mix(hc.dark, new Color(28, 22, 58), 0.35), new Color(7, 7, 18)));
        c.fill(clip);
        GameArt.glow(c, x + w / 2, py + 150, 195, hc.color, 0.4);
        GameArt.glow(c, x + w / 2, py + 106, 110, hc.glow, 0.22);
        for (int k = 0; k < 7; k++) {
            double sx = px + 30 + ((k * 67 + i * 31) % (int) (pw - 60));
            double sy = py + 26 + ((k * 43 + i * 17) % 120);
            GameArt.drawStarIcon(c, sx, sy, 3 + (k % 3) * 1.5,
                GameArt.alpha(GameArt.CREAM, 0.25 + 0.2 * sin(totalTime * 1.8 + k + i)));
        }
        GameArt.drawRuneRing(c, x + w / 2, py + ph - 24, 112, 16, totalTime, hc.color, 0.32);
        GameArt.drawHero(c, i, x + w / 2, py + ph - 10, 0.6, totalTime + i * 1.7, 0, sel ? 0.7 : 0.3);
        c.dispose();
        g.setColor(GameArt.alpha(sel ? hc.color : GameArt.GOLD, sel ? 0.9 : 0.3));
        g.setStroke(new BasicStroke(sel ? 2.2f : 1.4f));
        g.draw(new RoundRectangle2D.Double(px, py, pw, ph, 84, 84));

        if (sel) {
            double bw = 98;
            double bh = 24;
            double bx = x + w / 2 - bw / 2;
            double by = y - 12;
            GameArt.fillRound(g, bx, by, bw, bh, 24,
                new GradientPaint((float) bx, (float) by, hc.color, (float) (bx + bw), (float) by, GameArt.mix(hc.color, GameArt.GOLD_LIGHT, 0.5)));
            GameArt.strokeRound(g, bx, by, bw, bh, 24, GameArt.alpha(Color.WHITE, 0.35), 1.2);
            GameArt.spaced(g, "CHOSEN", (float) (x + w / 2), (float) (by + 16.5), GameArt.sans(10.5f, Font.BOLD), 2.2f, new Color(24, 16, 28), 1, false);
        }

        GameArt.text(g, hc.name, x + w / 2, y + 280, GameArt.display(31, Font.BOLD), GameArt.CREAM, 1, true);
        GameArt.spaced(g, hc.title.toUpperCase(), x + w / 2, y + 303, GameArt.sans(11, Font.BOLD), 2.4f,
            GameArt.mix(hc.color, Color.WHITE, 0.35), 1, false);
        GameArt.text(g, hc.tagline, x + w / 2, y + 325, GameArt.display(13.5f, Font.ITALIC), new Color(208, 200, 226, 220), 1, false);
        g.setColor(GameArt.alpha(GameArt.GOLD, 0.2));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Line2D.Double(x + 34, y + 338, x + w - 34, y + 338));
        drawStatRow(g, x + 34, x + 132, x + w - 86 - (x + 132), x + w - 34, y + 358, "HEALTH", hc.hp / 120.0, String.valueOf(hc.hp), hc.color);
        drawStatRow(g, x + 34, x + 132, x + w - 86 - (x + 132), x + w - 34, y + 382, "POWER", ((hc.atkMin + hc.atkMax) / 2.0) / 14.5, hc.atkMin + "-" + hc.atkMax,
            GameArt.mix(hc.color, hc.glow, 0.35));
        g.setColor(GameArt.alpha(GameArt.GOLD, 0.2));
        g.draw(new Line2D.Double(x + 34, y + 397, x + w - 34, y + 397));
        GameArt.spaced(g, hc.passiveTitle, x + w / 2, y + 423, GameArt.sans(10.5f, Font.BOLD), 2.2f, GameArt.mix(hc.color, Color.WHITE, 0.32), 1, false);
        GameArt.text(g, hc.passiveLines[0], x + w / 2, y + 446, GameArt.sans(12.5f, Font.PLAIN), new Color(214, 208, 232, 212), 1, false);
        GameArt.text(g, hc.passiveLines[1], x + w / 2, y + 464, GameArt.sans(12.5f, Font.PLAIN), new Color(214, 208, 232, 212), 1, false);
    }

    void paintFate(Graphics2D g) {
        if (realm == null) {
            return;
        }
        GameArt.drawRealm(g, realm, totalTime);
        GameArt.dim(g, 0.44);
        drawAmbient(g);
        drawHud(g);
        boolean boss = leftKind == CARD_BOSS;
        GameArt.spaced(g, boss ? "THE FINAL WAGER" : "FLOOR " + roman(floor) + " OF III", 640, 122,
            GameArt.sans(12, Font.BOLD), 4f, GameArt.GOLD, 1, true);
        GameArt.text(g, boss ? "The Dungeon Master rises" : "The Dungeon Master deals your fate", 640, 168,
            GameArt.display(40, Font.BOLD), GameArt.CREAM, 1, true);
        GameArt.text(g, fateTaunt, 640, 198, GameArt.display(17, Font.ITALIC), new Color(224, 214, 240, 225), 1, true);
        drawEncounterCard(g, 0, hover(fateCardRect(0)));
        if (!boss) {
            drawEncounterCard(g, 1, hover(fateCardRect(1)));
        }
        String hint = boss ? "Click the card or press [1] to face the Dungeon Master."
            : "Pick a card.    [1] Trial of Steel    ·    [2] Whisper of Fortune";
        GameArt.text(g, hint, 640, 732, GameArt.sans(13.5f, Font.PLAIN), new Color(216, 208, 232, 165), 1, false);
    }

    void drawEncounterCard(Graphics2D g, int idx, boolean hov) {
        int kind = idx == 0 ? leftKind : rightKind;
        boolean boss = kind == CARD_BOSS;
        boolean vaultCard = kind == CARD_VAULT;
        double lift = hov ? -10 : 0;
        double x = idx == 0 ? (boss ? 430 : 250) : 658;
        double y = 214 + lift;
        double w = boss ? 420 : 372;
        double h = 472;
        Color accent = boss ? GameArt.GOLD : vaultCard ? new Color(112, 232, 210) : new Color(255, 128, 104);
        if (hov) {
            GameArt.glow(g, x + w / 2, y + h / 2, w * 0.72, accent, 0.34);
        }
        g.setPaint(GameArt.vgrad(x, y, x, y + h, GameArt.mix(realm.skyMid, new Color(16, 14, 34), 0.62), new Color(10, 9, 22)));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 26, 26));
        g.setColor(hov ? GameArt.mix(accent, Color.WHITE, 0.25) : GameArt.alpha(GameArt.GOLD, 0.34));
        g.setStroke(new BasicStroke(hov ? 2.6f : 1.6f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 26, 26));

        GameArt.spaced(g, boss ? "THE FINAL WAGER" : vaultCard ? "WHISPER OF FORTUNE" : "TRIAL OF STEEL", (float) (x + w / 2), (float) (y + 34),
            GameArt.sans(11.5f, Font.BOLD), 3f, GameArt.mix(accent, Color.WHITE, 0.28), 1, false);

        double ax = x + 18;
        double ay = y + 50;
        double aw = w - 36;
        double ah = 196;
        Graphics2D c = (Graphics2D) g.create();
        RoundRectangle2D clip = new RoundRectangle2D.Double(ax, ay, aw, ah, 18, 18);
        c.clip(clip);
        c.setPaint(GameArt.vgrad(ax, ay, ax, ay + ah, GameArt.alpha(GameArt.mix(accent, Color.BLACK, 0.6), 0.55), new Color(8, 8, 20, 235)));
        c.fill(clip);
        GameArt.glow(c, x + w / 2, ay + ah * 0.64, aw * 0.62, vaultCard ? new Color(110, 214, 236) : accent, 0.42);
        for (int k = 0; k < 6; k++) {
            double sx = ax + 30 + ((k * 73 + idx * 41) % (int) (aw - 60));
            double sy = ay + 22 + ((k * 37 + idx * 23) % 90);
            GameArt.drawStarIcon(c, sx, sy, 3 + (k % 2) * 2, GameArt.alpha(GameArt.CREAM, 0.22 + 0.16 * sin(totalTime * 2 + k)));
        }
        if (vaultCard) {
            GameArt.drawRuneRing(c, x + w / 2, ay + ah - 22, 96, 15, totalTime, accent, 0.3);
            GameArt.drawTreasure(c, vault.art, x + w / 2, ay + ah * 0.5, 0.76, totalTime, accent);
        } else {
            double sc = boss ? 0.43 : 0.64;
            GameArt.drawEnemy(c, cardEnemy, x + w / 2, ay + ah + 2, sc, totalTime, 0, 1, 1);
        }
        c.setPaint(GameArt.vgrad(ax, ay + ah * 0.72, ax, ay + ah, new Color(8, 8, 20, 0), new Color(8, 8, 20, 150)));
        c.fill(clip);
        c.dispose();
        g.setColor(GameArt.alpha(accent, 0.38));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new RoundRectangle2D.Double(ax, ay, aw, ah, 18, 18));

        String title = vaultCard ? vault.name : cardEnemy.name;
        GameArt.text(g, title, x + w / 2, y + 292, GameArt.display(boss ? 29 : 27, Font.BOLD), GameArt.CREAM, 1, true);
        String sub = vaultCard ? "A vault untouched by time" : boss ? cardEnemy.subtitle : "Floor " + roman(floor) + " guardian";
        GameArt.text(g, sub, x + w / 2, y + 316, GameArt.display(13, Font.ITALIC), new Color(196, 188, 218, 215), 1, false);
        g.setColor(GameArt.alpha(GameArt.GOLD, 0.2));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Line2D.Double(x + 34, y + 330, x + w - 34, y + 330));
        String flavor = vaultCard ? vault.whisper : cardEnemy.flavor;
        GameArt.drawWrapped(g, flavor, (float) (x + w / 2), (float) (y + 354), (float) (w - 56), 19f,
            GameArt.sans(13f, Font.PLAIN), new Color(226, 218, 236, 226), 1, false);
        if (vaultCard) {
            drawPillGroup(g, x + w / 2, y + 402, new String[] {"FORTUNE AWAITS", "TRAP MAY BITE"}, new Color[] {GameArt.TEAL, GameArt.CRIMSON});
        } else {
            drawPillGroup(g, x + w / 2, y + 402,
                new String[] {"HP " + cardEnemy.maxHp, "ATK " + cardEnemy.dmgMin + "-" + cardEnemy.dmgMax,
                    (boss ? "WRATH " : "HEAVY ") + cardEnemy.heavyMin + "-" + cardEnemy.heavyMax},
                new Color[] {new Color(255, 140, 150), GameArt.GOLD, accent});
        }
        double fx0 = x + 26;
        double fw = w - 52;
        double fy0 = y + 426;
        double fh = 30;
        g.setPaint(GameArt.vgrad(fx0, fy0, fx0, fy0 + fh, GameArt.alpha(GameArt.mix(accent, new Color(20, 16, 36), 0.5), 0.92), new Color(12, 10, 24, 235)));
        g.fill(new RoundRectangle2D.Double(fx0, fy0, fw, fh, 30, 30));
        g.setColor(GameArt.alpha(accent, 0.68));
        g.setStroke(new BasicStroke(hov ? 2f : 1.4f));
        g.draw(new RoundRectangle2D.Double(fx0, fy0, fw, fh, 30, 30));
        String footer = boss ? "ENTER  ·  FACE THE MASTER" : vaultCard ? "ENTER  ·  TAKE OR LEAVE" : "ENTER  ·  CLAIM A RELIC";
        GameArt.spaced(g, footer, (float) (x + w / 2), (float) (fy0 + 19.6), GameArt.sans(11.5f, Font.BOLD), 1.8f,
            GameArt.mix(accent, Color.WHITE, 0.42), 1, false);
    }

    void paintVault(Graphics2D g) {
        if (realm == null || vault == null) {
            return;
        }
        GameArt.drawRealm(g, realm, totalTime);
        GameArt.dim(g, 0.5);
        drawAmbient(g);
        drawHud(g);
        GameArt.spaced(g, "A WHISPER OF FORTUNE", 640, 122, GameArt.sans(12, Font.BOLD), 4f, GameArt.GOLD, 1, true);
        GameArt.text(g, vault.name, 640, 168, GameArt.display(42, Font.BOLD), GameArt.CREAM, 1, true);
        GameArt.text(g, realm.name + "  ·  " + realm.tagline, 640, 197, GameArt.display(15, Font.ITALIC), new Color(204, 196, 224, 215), 1, false);

        // left: artifact showcase
        double lx = 76;
        double ly = 224;
        double lw = 508;
        double lh = 480;
        GameArt.glow(g, 330, 460, 330, GameArt.TEAL, 0.18);
        GameArt.fillRound(g, lx, ly, lw, lh, 28, GameArt.vgrad(lx, ly, lx, ly + lh, new Color(18, 40, 52, 215), new Color(9, 9, 22, 238)));
        Graphics2D c = (Graphics2D) g.create();
        RoundRectangle2D clip = new RoundRectangle2D.Double(lx, ly, lw, lh, 28, 28);
        c.clip(clip);
        GameArt.glow(c, 330, 440, 300, GameArt.TEAL, 0.42);
        for (int k = 0; k < 12; k++) {
            double sx = lx + 30 + ((k * 97 + 41) % (int) (lw - 60));
            double sy = ly + 28 + ((k * 53 + 19) % 300);
            GameArt.drawStarIcon(c, sx, sy, 3 + (k % 3) * 2, GameArt.alpha(GameArt.CREAM, 0.22 + 0.22 * sin(totalTime * 1.8 + k * 1.3)));
        }
        GameArt.drawRuneRing(c, 330, 586, 172, 27, totalTime, GameArt.TEAL, 0.38);
        c.setPaint(GameArt.vgrad(180, 592, 180, 630, new Color(64, 54, 86, 235), new Color(16, 14, 30, 235)));
        c.fill(new Ellipse2D.Double(180, 590, 300, 44));
        c.setColor(GameArt.alpha(GameArt.GOLD, 0.5));
        c.setStroke(new BasicStroke(2f));
        c.draw(new Ellipse2D.Double(180, 590, 300, 44));
        GameArt.drawTreasure(c, vault.art, 330, 430, 1.42, totalTime, GameArt.TEAL);
        c.dispose();
        GameArt.strokeRound(g, lx, ly, lw, lh, 28, GameArt.alpha(GameArt.TEAL, 0.36), 1.6);
        GameArt.spaced(g, "ARTIFACT OF " + realm.name.toUpperCase(), 330, 682, GameArt.sans(10.5f, Font.BOLD), 2.2f,
            GameArt.alpha(GameArt.GOLD, 0.55), 1, false);

        // right: story and choices
        double rx = 612;
        double ry = 224;
        double rw = 592;
        double rh = 480;
        GameArt.fillRound(g, rx, ry, rw, rh, 28, GameArt.vgrad(rx, ry, rx, ry + rh, new Color(18, 16, 38, 236), new Color(9, 8, 20, 242)));
        GameArt.strokeRound(g, rx, ry, rw, rh, 28, GameArt.alpha(GameArt.GOLD, 0.28), 1.6);
        if (!vaultResolved) {
            GameArt.spaced(g, "THE DUNGEON MASTER WHISPERS", 652, 270, GameArt.sans(11, Font.BOLD), 2.2f, GameArt.GOLD, 0, false);
            float yEnd = GameArt.drawWrapped(g, vault.whisper, 652, 308, 510, 29f, GameArt.display(21, Font.ITALIC),
                new Color(240, 232, 246), 0, false);
            GameArt.text(g, "What do you do?", 652, Math.min(410, yEnd + 8), GameArt.display(15, Font.ITALIC), new Color(196, 188, 218, 190), 0, false);
            drawChoiceButton(g, vaultTakeRect(), 1, "TAKE IT", "Fortune favors the bold. Or so they say.", GameArt.GOLD, hover(vaultTakeRect()), totalTime);
            drawChoiceButton(g, vaultLeaveRect(), 2, "LEAVE IT", "Take the safe road. Mend your wounds.", new Color(150, 174, 230), hover(vaultLeaveRect()), totalTime);
            GameArt.text(g, "One choice. No second chances.", 908, 672, GameArt.display(13.5f, Font.ITALIC), new Color(190, 182, 214, 120), 1, false);
        } else {
            GameArt.spaced(g, "THE CARDS ARE CAST", 652, 270, GameArt.sans(11, Font.BOLD), 2.2f, GameArt.alpha(vaultOutcomeColor, 0.95), 0, false);
            GameArt.text(g, vaultOutcomeTitle, 652, 312, GameArt.display(28, Font.BOLD), GameArt.CREAM, 0, true);
            GameArt.drawWrapped(g, vaultOutcomeBody, 654, 354, 508, 29f, GameArt.sans(16.5f, Font.PLAIN), new Color(228, 220, 238, 232), 0, false);
            g.setColor(GameArt.alpha(GameArt.GOLD, 0.2));
            g.setStroke(new BasicStroke(1f));
            g.draw(new Line2D.Double(652, 486, 1164, 486));
            GameArt.text(g, "Health  " + hero.health + " / " + hero.maxHealth, 652, 516, GameArt.sans(13.5f, Font.BOLD), GameArt.GOLD_LIGHT, 0, false);
            GameArt.text(g, "Score  " + hero.score, 1164, 516, GameArt.sans(13.5f, Font.BOLD), GameArt.GOLD_LIGHT, 2, false);
            drawCta(g, 816, 568, 336, 64, "CONTINUE", GameArt.GOLD, hover(vaultContinueRect()), true, totalTime);
            GameArt.text(g, "or press Enter", 984, 662, GameArt.display(13.5f, Font.ITALIC), new Color(190, 182, 214, 130), 1, false);
        }
    }

    void paintReward(Graphics2D g) {
        if (realm == null) {
            return;
        }
        GameArt.drawRealm(g, realm, totalTime);
        GameArt.dim(g, 0.5);
        drawAmbient(g);
        drawHud(g);
        GameArt.spaced(g, "THE SPOILS OF WAR", 640, 122, GameArt.sans(12, Font.BOLD), 4f, GameArt.GOLD, 1, true);
        GameArt.text(g, "Choose a boon", 640, 170, GameArt.display(44, Font.BOLD), GameArt.CREAM, 1, true);
        GameArt.text(g, "The Dungeon Master rarely gives gifts. Take one before he changes his mind.", 640, 198,
            GameArt.display(16.5f, Font.ITALIC), new Color(214, 206, 232, 220), 1, true);
        for (int i = 0; i < rewardChoices.size(); i++) {
            drawRelicCard(g, i, hover(rewardRect(i)));
        }
        GameArt.text(g, "Pick one relic. Its power lasts for the rest of this expedition.      [1]   [2]   [3]", 640, 730,
            GameArt.sans(13.5f, Font.PLAIN), new Color(216, 208, 232, 165), 1, false);
    }

    void drawRelicCard(Graphics2D g, int i, boolean hov) {
        Relic r = rewardChoices.get(i);
        double lift = hov ? -10 : 0;
        double x = 166 + i * 326;
        double y = 242 + lift;
        double w = 296;
        double h = 432;
        Color accent = r.color;
        if (hov) {
            GameArt.glow(g, x + w / 2, y + h / 2, 260, accent, 0.36);
        }
        g.setPaint(GameArt.vgrad(x, y, x, y + h, GameArt.mix(new Color(24, 20, 46), accent, 0.16), new Color(10, 9, 22)));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 26, 26));
        g.setColor(hov ? GameArt.mix(accent, Color.WHITE, 0.2) : GameArt.alpha(GameArt.GOLD, 0.3));
        g.setStroke(new BasicStroke(hov ? 2.6f : 1.6f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 26, 26));
        GameArt.spaced(g, "RELIC", (float) (x + w / 2), (float) (y + 29), GameArt.sans(10.5f, Font.BOLD), 3f, GameArt.alpha(GameArt.mix(accent, Color.WHITE, 0.3), 0.9), 1, false);

        double icx = x + w / 2;
        double icy = y + 112;
        GameArt.glow(g, icx, icy, 104, accent, hov ? 0.42 : 0.3);
        g.setPaint(new RadialGradientPaint(new Point2D.Float((float) icx, (float) icy), 68f, new float[] {0f, 1f},
            new Color[] {GameArt.alpha(GameArt.mix(accent, new Color(20, 16, 40), 0.55), 0.7), new Color(10, 9, 24, 180)}));
        g.fill(new Ellipse2D.Double(icx - 66, icy - 66, 132, 132));
        g.setColor(GameArt.alpha(accent, 0.36));
        g.setStroke(new BasicStroke(1.6f));
        g.draw(new Ellipse2D.Double(icx - 66, icy - 66, 132, 132));
        g.setStroke(new BasicStroke(1.2f, GameArt.CAP, GameArt.JOIN, 10f, new float[] {2f, 9f}, (float) (totalTime * 10)));
        g.setColor(GameArt.alpha(accent, 0.45));
        g.draw(new Ellipse2D.Double(icx - 76, icy - 76, 152, 152));
        GameArt.drawRelicIcon(g, r.icon, icx, icy, 106, accent, totalTime + i);

        GameArt.text(g, r.name, icx, y + 208, GameArt.display(26, Font.BOLD), GameArt.CREAM, 1, true);
        g.setColor(GameArt.alpha(GameArt.GOLD, 0.2));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Line2D.Double(x + 34, y + 224, x + w - 34, y + 224));
        float yEnd = GameArt.drawWrapped(g, r.desc, (float) icx, (float) (y + 254), 244f, 22f, GameArt.sans(15.5f, Font.BOLD),
            new Color(244, 236, 224), 1, false);
        float fy = Math.max(yEnd + 10f, (float) (y + 308));
        GameArt.drawWrapped(g, r.flavor, (float) icx, fy, 240f, 18.5f, GameArt.display(12.5f, Font.ITALIC),
            new Color(188, 180, 212, 215), 1, false);

        double fx0 = x + 22;
        double fw = w - 44;
        double fy0 = y + 368;
        double fh = 34;
        g.setPaint(GameArt.vgrad(fx0, fy0, fx0, fy0 + fh, GameArt.alpha(GameArt.mix(accent, new Color(20, 16, 36), 0.55), 0.92), new Color(12, 10, 24, 238)));
        g.fill(new RoundRectangle2D.Double(fx0, fy0, fw, fh, 34, 34));
        g.setColor(GameArt.alpha(accent, hov ? 0.95 : 0.62));
        g.setStroke(new BasicStroke(hov ? 2f : 1.4f));
        g.draw(new RoundRectangle2D.Double(fx0, fy0, fw, fh, 34, 34));
        GameArt.spaced(g, "CLAIM BOON", (float) icx, (float) (fy0 + 21.6), GameArt.sans(11.5f, Font.BOLD), 2.2f,
            GameArt.mix(accent, Color.WHITE, 0.45), 1, false);
    }

    void drawSlash(Graphics2D g, double cx, double cy, double prog, Color color, boolean big, Color alt) {
        double a = GameArt.clamp(prog, 0, 1);
        int arcs = big ? 3 : 1;
        double r = big ? 112 : 88;
        for (int k = 0; k < arcs; k++) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(cx, cy);
            g2.rotate(-0.65 + k * 0.42 + (big ? -0.2 : 0));
            g2.setStroke(new BasicStroke(big ? 12f : 10f, GameArt.CAP, GameArt.JOIN));
            g2.setColor(GameArt.alpha(k == 1 && big ? alt : color, 0.9 * (1 - a)));
            double start = -50 + a * 80 + k * 18;
            g2.draw(new Arc2D.Double(-r, -r, r * 2, r * 2, start, 96 - a * 40, Arc2D.OPEN));
            g2.setStroke(new BasicStroke(3f, GameArt.CAP, GameArt.JOIN));
            g2.setColor(GameArt.alpha(Color.WHITE, 0.85 * (1 - a)));
            g2.draw(new Arc2D.Double(-r + 4, -r + 4, (r - 4) * 2, (r - 4) * 2, start + 8, 70 - a * 34, Arc2D.OPEN));
            g2.dispose();
        }
    }

    void paintCombat(Graphics2D g) {
        if (realm == null || hero == null || enemy == null) {
            return;
        }
        boolean boss = enemy.boss;
        GameArt.drawRealm(g, realm, totalTime);
        GameArt.dim(g, 0.2);
        drawAmbient(g);
        drawHud(g);

        double hcx = 272;
        double hFeet = 612;
        double hdx = 0;
        double hAura = 0.16 + 0.05 * sin(totalTime * 1.5);
        if (combatPhase == PH_PLAYER_ACT && (combatAction == ACT_ATTACK || combatAction == ACT_SKILL)) {
            double dur = actionDuration();
            double p = GameArt.clamp(combatTime / dur, 0, 1);
            hdx = sin(p * Math.PI) * (combatAction == ACT_SKILL ? 58 : 72);
            if (combatAction == ACT_SKILL) {
                hAura = 0.55 + 0.45 * sin(p * Math.PI);
            } else {
                hAura = 0.2 + 0.25 * sin(p * Math.PI);
            }
        } else if (combatPhase == PH_ENEMY_ACT) {
            double hit = GameArt.clamp((combatTime - 0.36) / 0.3, 0, 1);
            if (hit > 0 && hit < 1) {
                hdx = -sin(hit * Math.PI) * 20;
            }
            if (guarding && !impactDone) {
                hAura = 0.35;
            }
        }

        double ecx = 948;
        double eFeet = boss ? 616 : 610;
        double eScale = boss ? 0.86 : 1.02;
        double edx = 0;
        double eAlpha = 1;
        double eScaleMul = 1;
        if (combatPhase == PH_ENEMY_ACT) {
            double p = GameArt.clamp(combatTime / 0.86, 0, 1);
            edx = -sin(p * Math.PI) * (enemy.nextHeavy ? 105 : 76);
        } else if (combatPhase == PH_PLAYER_ACT) {
            if (impactDone && combatAction >= 0 && combatAction <= ACT_SKILL) {
                double k = GameArt.clamp((combatTime - impactTime()) / 0.24, 0, 1);
                edx = sin(k * Math.PI) * 16;
            }
        } else if (combatPhase == PH_VICTORY_WAIT) {
            double k = GameArt.clamp(combatTime / 0.95, 0, 1);
            eAlpha = 1 - k * k;
            eScaleMul = 1 - 0.12 * k;
            edx = sin(k * Math.PI * 3) * 6 * (1 - k);
        } else {
            double k = GameArt.clamp(stateTime / 0.45, 0, 1);
            eAlpha = k;
            eScaleMul = 0.94 + 0.06 * GameArt.easeOut(k);
        }

        GameArt.drawEnemy(g, enemy, ecx, eFeet, eScale, totalTime, edx, eAlpha, eScaleMul);
        GameArt.drawHero(g, hero.cls.id, hcx, hFeet, 1.03, totalTime, hdx, hAura);
        if (guarding) {
            GameArt.drawGuardBubble(g, hcx, 466, 124, totalTime, hero.cls.glow);
        }

        if (combatPhase == PH_PLAYER_ACT && impactDone && combatAction >= 0 && combatAction <= ACT_SKILL) {
            double k = GameArt.clamp((combatTime - impactTime()) / 0.24, 0, 1);
            if (k < 1) {
                boolean skill = combatAction == ACT_SKILL;
                GameArt.glow(g, ecx, 425, skill ? 180 : 150, hero.cls.glow, 0.55 * (1 - k));
                drawSlash(g, ecx, 430, k, skill ? hero.cls.glow : Color.WHITE, skill, hero.cls.color);
            }
        }
        if (combatPhase == PH_ENEMY_ACT) {
            double k = GameArt.clamp((combatTime - 0.34) / 0.3, 0, 1);
            if (k > 0 && k < 1) {
                GameArt.glow(g, hcx, 432, enemy.nextHeavy ? 165 : 125, enemy.nextHeavy ? GameArt.CRIMSON : GameArt.ROSE, 0.5 * (1 - k));
                drawSlash(g, hcx, 438, k, enemy.nextHeavy ? GameArt.CRIMSON : GameArt.GOLD_LIGHT, enemy.nextHeavy, enemy.a);
            }
        }
        if (combatPhase == PH_PLAYER_ACT && impactDone && combatAction == ACT_POTION) {
            double k = GameArt.clamp((combatTime - impactTime()) / 0.35, 0, 1);
            if (k < 1) {
                GameArt.glow(g, hcx, 440, 150, new Color(124, 242, 164), 0.45 * (1 - k));
            }
        }

        // enemy intent plaque
        double px = 812;
        double py = 102;
        double pw = 400;
        double ph = 58;
        Color intentAccent = enemy.nextHeavy ? new Color(255, 118, 112) : GameArt.GOLD;
        if (enemy.nextHeavy) {
            GameArt.glow(g, px + pw / 2, py + ph / 2, 190, GameArt.CRIMSON, 0.22);
        }
        GameArt.fillRound(g, px, py, pw, ph, 18, GameArt.vgrad(px, py, px, py + ph, new Color(16, 14, 34, 234), new Color(9, 8, 20, 240)));
        GameArt.strokeRound(g, px, py, pw, ph, 18, GameArt.alpha(intentAccent, enemy.nextHeavy ? 0.82 : 0.45), enemy.nextHeavy ? 2.2 : 1.5);
        g.setColor(GameArt.alpha(intentAccent, 0.16));
        g.fill(new Ellipse2D.Double(px + 16, py + 12, 34, 34));
        g.setColor(GameArt.alpha(intentAccent, 0.6));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new Ellipse2D.Double(px + 16, py + 12, 34, 34));
        if (enemy.nextHeavy) {
            GameArt.drawStarIcon(g, px + 33, py + 29, 10, intentAccent);
        } else {
            GameArt.drawSwordIcon(g, px + 33, py + 30, 22, intentAccent, 0.7);
        }
        GameArt.spaced(g, enemy.nextHeavy ? "HEAVY INTENT" : "NEXT MOVE", px + 64, py + 23, GameArt.sans(10, Font.BOLD), 2f,
            GameArt.alpha(intentAccent, 0.9), 0, false);
        GameArt.text(g, enemy.intentText + "  ·  " + enemy.nextDamage + " DMG", px + 64, py + 45, GameArt.sans(18.5f, Font.BOLD),
            enemy.nextHeavy ? new Color(255, 202, 192) : GameArt.CREAM, 0, false);

        // enemy name and health
        GameArt.text(g, enemy.name, ecx, 204, GameArt.display(boss ? 24 : 25, Font.BOLD), GameArt.CREAM, 1, true);
        drawMeter(g, 800, 216, 296, 22, enemy.displayHp, enemy.maxHp, new Color(188, 46, 76), new Color(255, 118, 104),
            "HP " + enemy.hp + " / " + enemy.maxHp, 12.5f);

        // action panel
        g.setPaint(GameArt.vgrad(0, 632, 0, 800, new Color(10, 9, 20, 240), new Color(6, 6, 14, 250)));
        g.fillRect(0, 632, W, 168);
        g.setColor(GameArt.alpha(GameArt.GOLD, 0.25));
        g.fillRect(0, 632, W, 2);
        GameArt.glow(g, 640, 632, 420, hero.cls.color, 0.10);

        String hint;
        Color hintCol = new Color(224, 216, 238, 218);
        if (combatPhase == PH_PLAYER) {
            hint = "Your turn.  Read the omen, then choose an action.";
        } else if (combatPhase == PH_PLAYER_ACT) {
            if (combatAction == ACT_ATTACK) {
                hint = "You strike!";
            } else if (combatAction == ACT_SKILL) {
                hint = hero.cls.skillName + "!";
                hintCol = GameArt.mix(hero.cls.glow, Color.WHITE, 0.35);
            } else if (combatAction == ACT_GUARD) {
                hint = "You brace behind your guard.";
                hintCol = GameArt.mix(hero.cls.glow, Color.WHITE, 0.35);
            } else {
                hint = "You drink deeply from the flask.";
                hintCol = new Color(150, 242, 178);
            }
        } else if (combatPhase == PH_ENEMY_ACT) {
            hint = enemy.name + " unleashes " + enemy.intentText + "!";
            hintCol = enemy.nextHeavy ? new Color(255, 166, 156) : new Color(255, 214, 180);
        } else {
            hint = "The enemy falls.  The Dungeon Master is already dealing the next card...";
            hintCol = GameArt.GOLD_LIGHT;
        }
        GameArt.text(g, hint, 640, 664, GameArt.display(16, Font.BOLD), hintCol, 1, true);

        boolean canAct = combatPhase == PH_PLAYER && !heroDead;
        boolean[] enabled = {canAct, canAct && hero.skill > 0, canAct, canAct && hero.potions > 0 && hero.health < hero.maxHealth};
        String[] labels = {"ATTACK", "SKILL", "GUARD", "POTION"};
        String[] subs = new String[4];
        subs[0] = hero.attackMin() + "-" + hero.attackMax() + " damage  ·  " + hero.critPercent() + "% crit";
        subs[1] = hero.skill > 0 ? hero.cls.skillName + "  ·  " + hero.skillMin() + "-" + hero.skillMax() : "No charges left";
        subs[2] = "Block " + hero.guardPercent() + "% of the next hit";
        subs[3] = hero.potions <= 0 ? "No potions left" : hero.health >= hero.maxHealth ? "Health is full" : "Heal " + hero.potionHeal() + "  ·  " + hero.potions + " left";
        Color[] accents = {new Color(255, 128, 104), GameArt.mix(hero.cls.color, hero.cls.glow, 0.35), new Color(130, 186, 255), new Color(118, 228, 152)};
        for (int i = 0; i < 4; i++) {
            drawActionButton(g, i, labels[i], subs[i], accents[i], enabled[i], enabled[i] && hover(actionRect(i)));
        }
    }

    // ------------------------------------------------------------------ endings

    void drawBrokenCrown(Graphics2D g, double cx, double cy, double size, double t) {
        GameArt.glow(g, cx, cy, size * 1.15, GameArt.GOLD, 0.26 + 0.06 * sin(t * 1.4));
        double gap = size * 0.045 + sin(t * 1.1) * size * 0.012;
        for (int side = -1; side <= 1; side += 2) {
            Graphics2D c = (Graphics2D) g.create();
            double clipX = side < 0 ? cx - size * 2 : cx + gap;
            c.clip(new Rectangle2D.Double(clipX, cy - size * 2, size * 2 - gap, size * 4));
            c.translate(cx, cy);
            c.rotate(side * 0.18);
            c.translate(-cx, -cy + size * 0.05);
            GameArt.drawCrown(c, cx, cy, size, GameArt.GOLD, GameArt.ROSE);
            c.dispose();
        }
        Path2D crack = new Path2D.Double();
        crack.moveTo(cx + gap * 0.4, cy - size * 0.36);
        crack.lineTo(cx + size * 0.035, cy - size * 0.12);
        crack.lineTo(cx - size * 0.045, cy + size * 0.06);
        crack.lineTo(cx + size * 0.03, cy + size * 0.28);
        g.setColor(GameArt.alpha(GameArt.GOLD_LIGHT, 0.85));
        g.setStroke(new BasicStroke((float) Math.max(2, size * 0.02), GameArt.CAP, GameArt.JOIN));
        g.draw(crack);
    }

    void paintVictory(Graphics2D g) {
        Realm r = realm != null ? realm : GameData.REALMS[0];
        GameArt.drawRealm(g, r, totalTime);
        g.setPaint(GameArt.vgrad(0, 0, 0, H, new Color(64, 32, 16, 80), new Color(10, 8, 22, 178)));
        g.fillRect(0, 0, W, H);
        drawAmbient(g);
        GameArt.glow(g, 640, 120, 620, new Color(255, 196, 110), 0.2 + 0.05 * sin(totalTime * 1.3));
        for (int k = 0; k < 7; k++) {
            double ang = -0.9 + k * 0.3 + sin(totalTime * 0.4 + k) * 0.04;
            double len = 720;
            Path2D ray = new Path2D.Double();
            ray.moveTo(640, -40);
            ray.lineTo(640 + cos(ang - 0.045) * len, -40 + sin(ang - 0.045) * len);
            ray.lineTo(640 + cos(ang + 0.045) * len, -40 + sin(ang + 0.045) * len);
            ray.closePath();
            g.setPaint(new GradientPaint(640f, -40f, GameArt.alpha(new Color(255, 226, 160), 0.10),
                640f + (float) (cos(ang) * len), -40f + (float) (sin(ang) * len), new Color(255, 226, 160, 0)));
            g.fill(ray);
        }
        if (hero != null) {
            GameArt.glow(g, 232, 470, 240, hero.cls.color, 0.3);
            GameArt.drawHero(g, hero.cls.id, 232, 606, 1.24, totalTime, 0, 0.4);
        }
        GameArt.fillRound(g, 96, 596, 272, 16, 16, new Color(0, 0, 0, 90));
        drawBrokenCrown(g, 1046, 432, 188, totalTime);
        GameArt.spaced(g, "THE EMBER CROWN IS BROKEN", 640, 62, GameArt.sans(12.5f, Font.BOLD), 4.2f, GameArt.GOLD, 1, true);
        GameArt.gradientText(g, "The Dungeon Master falls", 640, 146, GameArt.display(64, Font.BOLD),
            new GradientPaint(0, 88, new Color(255, 246, 218), 0, 152, new Color(246, 158, 76)), true);
        GameArt.text(g, "The cards scatter, the crown splits, and the dungeon finally lets you go.", 640, 181,
            GameArt.display(17, Font.ITALIC), new Color(236, 226, 240, 228), 1, true);
        if (hero != null) {
            drawRunStats(g, 388, 242, 504, 300, "Chronicle of your run", GameArt.GOLD);
        }
        drawCta(g, 456, 600, 368, 64, "PLAY AGAIN", GameArt.GOLD, hover(endingPrimaryRect()), true, totalTime);
        boolean qh = hover(endingQuitRect());
        GameArt.text(g, "Leave the dungeon", 640, 711, GameArt.sans(13, Font.PLAIN),
            qh ? GameArt.GOLD_LIGHT : new Color(210, 200, 220, 150), 1, false);
        if (qh) {
            g.setColor(GameArt.alpha(GameArt.GOLD_LIGHT, 0.7));
            g.setStroke(new BasicStroke(1f));
            g.draw(new Line2D.Double(580, 718, 700, 718));
        }
    }

    void paintDefeat(Graphics2D g) {
        Realm r = realm != null ? realm : GameData.REALMS[0];
        GameArt.drawRealm(g, r, totalTime);
        GameArt.dim(g, 0.6);
        g.setPaint(GameArt.vgrad(0, 0, 0, H, new Color(64, 14, 30, 96), new Color(12, 6, 18, 120)));
        g.fillRect(0, 0, W, H);
        drawAmbient(g);
        GameArt.glow(g, 1066, 460, 150, new Color(178, 168, 198), 0.16);
        GameArt.drawSwordIcon(g, 1066, 436, 178, new Color(178, 168, 198, 225), 0.3);
        GameArt.fillRound(g, 930, 520, 272, 18, 18, new Color(0, 0, 0, 110));
        GameArt.spaced(g, "THE DUNGEON CLAIMS ANOTHER", 640, 62, GameArt.sans(12.5f, Font.BOLD), 4.2f, new Color(226, 120, 134), 1, true);
        GameArt.gradientText(g, "FALLEN", 640, 148, GameArt.display(82, Font.BOLD),
            new GradientPaint(0, 82, new Color(236, 222, 238), 0, 154, new Color(150, 84, 128)), true);
        GameArt.text(g, "You collapse. The cards remain on the table, waiting for the next hand.", 640, 182,
            GameArt.display(17, Font.ITALIC), new Color(222, 210, 228, 220), 1, true);
        if (hero != null) {
            drawRunStats(g, 388, 242, 504, 300, "What the dungeon remembers", new Color(196, 156, 200));
        }
        drawCta(g, 456, 600, 368, 64, "RISE AGAIN", new Color(212, 168, 196), hover(endingPrimaryRect()), true, totalTime);
        boolean qh = hover(endingQuitRect());
        GameArt.text(g, "Leave the dungeon", 640, 711, GameArt.sans(13, Font.PLAIN),
            qh ? GameArt.GOLD_LIGHT : new Color(210, 200, 220, 150), 1, false);
        if (qh) {
            g.setColor(GameArt.alpha(GameArt.GOLD_LIGHT, 0.7));
            g.setStroke(new BasicStroke(1f));
            g.draw(new Line2D.Double(580, 718, 700, 718));
        }
    }

    void drawRunStats(Graphics2D g, double x, double y, double w, double h, String title, Color accent) {
        GameArt.glow(g, x + w / 2, y + h / 2, w * 0.72, accent, 0.12);
        g.setPaint(GameArt.vgrad(x, y, x, y + h, new Color(20, 17, 42, 236), new Color(9, 8, 20, 244)));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 24, 24));
        g.setColor(GameArt.alpha(accent, 0.42));
        g.setStroke(new BasicStroke(1.6f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 24, 24));
        GameArt.spaced(g, title.toUpperCase(), (float) (x + w / 2), (float) (y + 30), GameArt.sans(10.5f, Font.BOLD), 2.6f,
            GameArt.alpha(GameArt.mix(accent, Color.WHITE, 0.3), 0.92), 1, false);
        GameArt.spaced(g, "HERO", (float) (x + 34), (float) (y + 78), GameArt.sans(10.5f, Font.BOLD), 2.2f,
            new Color(176, 168, 200, 200), 0, false);
        GameArt.text(g, hero.name + "  ·  " + hero.cls.name, (float) (x + w - 34), (float) (y + 78), GameArt.sans(14.5f, Font.BOLD),
            GameArt.CREAM, 2, false);
        GameArt.spaced(g, "DEPTH", (float) (x + 34), (float) (y + 106), GameArt.sans(10.5f, Font.BOLD), 2.2f,
            new Color(176, 168, 200, 200), 0, false);
        GameArt.text(g, "Floor " + roman(floor) + " of III", (float) (x + w - 34), (float) (y + 106), GameArt.sans(14.5f, Font.BOLD),
            GameArt.CREAM, 2, false);
        GameArt.spaced(g, "ENEMIES FELLED", (float) (x + 34), (float) (y + 134), GameArt.sans(10.5f, Font.BOLD), 2.2f,
            new Color(176, 168, 200, 200), 0, false);
        GameArt.text(g, String.valueOf(hero.enemiesSlain), (float) (x + w - 34), (float) (y + 134), GameArt.sans(14.5f, Font.BOLD),
            GameArt.CREAM, 2, false);
        GameArt.spaced(g, "RELICS CLAIMED", (float) (x + 34), (float) (y + 162), GameArt.sans(10.5f, Font.BOLD), 2.2f,
            new Color(176, 168, 200, 200), 0, false);
        GameArt.text(g, String.valueOf(hero.relicsFound), (float) (x + w - 34), (float) (y + 162), GameArt.sans(14.5f, Font.BOLD),
            GameArt.CREAM, 2, false);
        g.setColor(GameArt.alpha(GameArt.GOLD, 0.22));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Line2D.Double(x + 34, y + 186, x + w - 34, y + 186));
        GameArt.spaced(g, "FINAL SCORE", (float) (x + 34), (float) (y + 242), GameArt.sans(11.5f, Font.BOLD), 2.8f,
            GameArt.GOLD, 0, false);
        GameArt.text(g, String.valueOf(hero.score), (float) (x + w - 34), (float) (y + 256), GameArt.display(40, Font.BOLD),
            GameArt.GOLD_LIGHT, 2, true);
        GameArt.text(g, "Total glory earned  ·  bonus for the Ember Crown", (float) (x + 34), (float) (y + 272), GameArt.sans(11f, Font.PLAIN),
            new Color(186, 180, 208, 150), 0, false);
    }

    // ------------------------------------------------------------------ HUD and widgets

    void drawHud(Graphics2D g) {
        if (hero == null) {
            return;
        }
        g.setPaint(GameArt.vgrad(0, 0, 0, 86, new Color(9, 8, 20, 235), new Color(8, 7, 18, 210)));
        g.fillRect(0, 0, W, 86);
        g.setColor(GameArt.alpha(GameArt.GOLD, 0.32));
        g.fillRect(0, 86, W, 1);
        g.setPaint(GameArt.vgrad(0, 87, 0, 104, new Color(4, 4, 10, 120), new Color(4, 4, 10, 0)));
        g.fillRect(0, 87, W, 17);

        GameArt.glow(g, 54, 43, 44, hero.cls.color, 0.35);
        g.setColor(new Color(14, 12, 30, 240));
        g.fill(new Ellipse2D.Double(26, 15, 56, 56));
        g.setColor(GameArt.alpha(hero.cls.color, 0.8));
        g.setStroke(new BasicStroke(1.8f));
        g.draw(new Ellipse2D.Double(26, 15, 56, 56));
        GameArt.drawClassEmblem(g, hero.cls.id, 54, 43, 19, GameArt.mix(hero.cls.color, Color.WHITE, 0.2));
        GameArt.text(g, hero.name, 96, 39, GameArt.display(24, Font.BOLD), GameArt.CREAM, 0, true);
        GameArt.spaced(g, hero.cls.name.toUpperCase() + "  ·  FLOOR " + roman(floor) + " OF III", 97, 61,
            GameArt.sans(11, Font.BOLD), 1.8f, GameArt.mix(hero.cls.color, Color.WHITE, 0.25), 0, false);

        double hpFrac = hero.maxHealth > 0 ? hero.health / (double) hero.maxHealth : 0;
        if (hpFrac <= 0.3 && hero.health > 0) {
            GameArt.glow(g, 459, 42, 170, GameArt.CRIMSON, 0.18 + 0.12 * (0.5 + 0.5 * sin(totalTime * 5)));
        }
        Color hpLow = new Color(178, 42, 72);
        Color hpHi = hpFrac <= 0.3 ? new Color(255, 104, 104) : new Color(236, 84, 110);
        drawMeter(g, 334, 32, 250, 20, hero.displayHealth, hero.maxHealth, hpLow, hpHi,
            "HP  " + hero.health + " / " + hero.maxHealth, 12.5f);

        GameArt.spaced(g, "POTIONS", 606, 27, GameArt.sans(10, Font.BOLD), 1.8f, new Color(176, 170, 200, 190), 0, false);
        for (int i = 0; i < 2; i++) {
            double cx = 616 + i * 28;
            if (i < hero.potions) {
                GameArt.glow(g, cx, 48, 19, new Color(124, 242, 164), 0.28);
                GameArt.drawFlaskIcon(g, cx, 48, 24, new Color(124, 242, 164));
            } else {
                GameArt.drawFlaskIcon(g, cx, 48, 24, new Color(110, 106, 130, 95));
            }
        }

        GameArt.spaced(g, "SKILL", 680, 27, GameArt.sans(10, Font.BOLD), 1.8f, new Color(176, 170, 200, 190), 0, false);
        for (int i = 0; i < hero.skillMax; i++) {
            double cx = 690 + i * 16;
            double cy = 47;
            if (i < hero.skill) {
                GameArt.glow(g, cx, cy, 13, hero.cls.glow, 0.35);
                g.setColor(GameArt.mix(hero.cls.glow, Color.WHITE, 0.3));
            } else {
                g.setColor(new Color(74, 70, 98, 170));
            }
            g.fill(new Ellipse2D.Double(cx - 5.2, cy - 5.2, 10.4, 10.4));
            g.setColor(new Color(9, 8, 20, 220));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(new Ellipse2D.Double(cx - 5.2, cy - 5.2, 10.4, 10.4));
        }

        GameArt.spaced(g, "RELICS", 1222, 27, GameArt.sans(10, Font.BOLD), 1.8f, new Color(176, 170, 200, 190), 2, false);
        if (hero.relics.isEmpty()) {
            GameArt.text(g, "none yet", 1222, 52, GameArt.sans(12, Font.ITALIC), new Color(190, 184, 214, 115), 2, false);
        } else {
            for (int i = 0; i < hero.relics.size() && i < 6; i++) {
                Relic r = hero.relics.get(i);
                double cx = 1222 - 14 - i * 34;
                double cy = 49;
                g.setColor(new Color(12, 11, 26, 238));
                g.fill(new Ellipse2D.Double(cx - 15, cy - 15, 30, 30));
                g.setColor(GameArt.alpha(r.color, 0.7));
                g.setStroke(new BasicStroke(1.4f));
                g.draw(new Ellipse2D.Double(cx - 15, cy - 15, 30, 30));
                GameArt.drawRelicIcon(g, r.icon, cx, cy, 20, r.color, 0);
            }
        }
    }

    void drawMeter(Graphics2D g, double x, double y, double w, double h, double shown, double max,
                   Color c1, Color c2, String text, float fontSize) {
        g.setColor(new Color(9, 8, 20, 235));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, h, h));
        double frac = max > 0 ? GameArt.clamp(shown / max, 0, 1) : 0;
        if (frac > 0.001) {
            double fw = Math.max(h, w * frac);
            Graphics2D c = (Graphics2D) g.create();
            c.clip(new RoundRectangle2D.Double(x, y, fw, h, h, h));
            c.setPaint(new GradientPaint((float) x, (float) y, c1, (float) x, (float) (y + h), c2));
            c.fill(new Rectangle2D.Double(x, y, fw, h));
            c.setColor(GameArt.alpha(Color.WHITE, 0.22));
            c.fill(new Rectangle2D.Double(x, y + 1.5, fw, h * 0.32));
            c.dispose();
        }
        g.setColor(GameArt.alpha(GameArt.GOLD, 0.42));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, h, h));
        if (text != null) {
            GameArt.text(g, text, (float) (x + w / 2), (float) (y + h / 2 + fontSize * 0.36), GameArt.sans(fontSize, Font.BOLD),
                new Color(255, 248, 236), 1, true);
        }
    }

    void drawStatRow(Graphics2D g, double labelX, double barX, double barW, double valueX, double cy,
                     String label, double frac, String value, Color color) {
        GameArt.spaced(g, label, (float) labelX, (float) (cy + 4), GameArt.sans(10, Font.BOLD), 1.6f,
            new Color(180, 172, 204, 200), 0, false);
        drawMeter(g, barX, cy - 4.5, barW, 9, frac, 1.0, GameArt.mix(color, new Color(20, 16, 38), 0.25),
            GameArt.mix(color, Color.WHITE, 0.2), null, 1f);
        GameArt.text(g, value, (float) valueX, (float) (cy + 4.5), GameArt.sans(12.5f, Font.BOLD), GameArt.CREAM, 2, false);
    }

    void drawCta(Graphics2D g, double x, double y, double w, double h, String label, Color accent,
                 boolean hov, boolean enabled, double t) {
        if (!enabled) {
            hov = false;
        }
        if (hov) {
            y -= 2;
            GameArt.glow(g, x + w / 2, y + h / 2, w * 0.62, accent, 0.3);
        }
        Color top = enabled ? GameArt.mix(accent, Color.WHITE, 0.26) : new Color(96, 92, 112);
        Color bot = enabled ? GameArt.mix(accent, new Color(26, 16, 36), 0.55) : new Color(48, 46, 62);
        g.setPaint(GameArt.vgrad(x, y, x, y + h, top, bot));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 18, 18));
        g.setColor(enabled ? GameArt.alpha(GameArt.mix(accent, Color.WHITE, 0.55), hov ? 0.95 : 0.8) : GameArt.alpha(Color.WHITE, 0.25));
        g.setStroke(new BasicStroke(hov ? 2.2f : 1.6f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 18, 18));
        g.setColor(GameArt.alpha(Color.WHITE, enabled ? (hov ? 0.42 : 0.3) : 0.12));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new Line2D.Double(x + 16, y + 3.2, x + w - 16, y + 3.2));
        Font f = GameArt.sans(17.5f, Font.BOLD);
        float tracking = w < 360 ? 2.0f : 2.6f;
        Color tc = enabled ? new Color(30, 18, 28) : new Color(140, 136, 156);
        GameArt.spaced(g, label, (float) (x + w / 2), (float) (y + h / 2 + 6.5), f, tracking, tc, 1, false);
    }

    void drawChoiceButton(Graphics2D g, Rectangle2D r, int num, String title, String sub, Color accent,
                          boolean hov, double t) {
        double x = r.getX();
        double y = r.getY();
        double w = r.getWidth();
        double h = r.getHeight();
        if (hov) {
            y -= 2;
            GameArt.glow(g, x + w / 2, y + h / 2, w * 0.6, accent, 0.28);
        }
        g.setPaint(GameArt.vgrad(x, y, x, y + h, GameArt.mix(accent, new Color(22, 18, 40), 0.82), new Color(10, 9, 22, 242)));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 20, 20));
        g.setColor(GameArt.alpha(accent, hov ? 0.95 : 0.45));
        g.setStroke(new BasicStroke(hov ? 2.4f : 1.5f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 20, 20));
        g.setColor(GameArt.alpha(Color.WHITE, hov ? 0.28 : 0.12));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Line2D.Double(x + 16, y + 3, x + w - 16, y + 3));

        double bx = x + 44;
        double by = y + h / 2;
        GameArt.glow(g, bx, by, 30, accent, hov ? 0.4 : 0.22);
        g.setPaint(new GradientPaint((float) (bx - 19), (float) (by - 19), GameArt.mix(accent, Color.WHITE, 0.3),
            (float) (bx + 19), (float) (by + 19), GameArt.mix(accent, new Color(40, 24, 44), 0.5)));
        g.fill(new Ellipse2D.Double(bx - 19, by - 19, 38, 38));
        g.setColor(GameArt.alpha(Color.WHITE, 0.35));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Ellipse2D.Double(bx - 19, by - 19, 38, 38));
        GameArt.text(g, String.valueOf(num), (float) bx, (float) (by + 7), GameArt.display(19, Font.BOLD), new Color(26, 16, 28), 1, false);

        GameArt.spaced(g, title, (float) (x + 82), (float) (y + 34), GameArt.sans(15.5f, Font.BOLD), 2.2f, GameArt.CREAM, 0, true);
        GameArt.text(g, sub, (float) (x + 82), (float) (y + 57), GameArt.sans(12.5f, Font.PLAIN), new Color(214, 206, 232, 204), 0, false);
        if (hov) {
            GameArt.drawStarIcon(g, x + w - 34, y + h / 2, 9, accent);
        }
    }

    void drawActionButton(Graphics2D g, int slot, String label, String sub, Color accent,
                          boolean enabled, boolean hov) {
        double[] xs = {131, 419, 707, 935};
        double[] ws = {274, 274, 214, 214};
        double x = xs[slot];
        double w = ws[slot];
        double y = 686;
        double h = 78;
        if (hov) {
            y -= 2;
            GameArt.glow(g, x + w / 2, y + h / 2, w * 0.62, accent, 0.3);
        }
        Color top = enabled ? GameArt.mix(accent, new Color(24, 20, 44), 0.72) : new Color(34, 32, 48);
        Color bot = enabled ? new Color(12, 11, 26, 244) : new Color(20, 19, 30, 240);
        g.setPaint(GameArt.vgrad(x, y, x, y + h, top, bot));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 18, 18));
        g.setColor(enabled ? GameArt.alpha(accent, hov ? 0.95 : 0.5) : GameArt.alpha(Color.WHITE, 0.14));
        g.setStroke(new BasicStroke(hov ? 2.4f : 1.5f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 18, 18));
        g.setColor(GameArt.alpha(Color.WHITE, enabled ? (hov ? 0.3 : 0.14) : 0.06));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Line2D.Double(x + 14, y + 3, x + w - 14, y + 3));

        double ix = x + 38;
        double iy = y + h / 2;
        Color ic = enabled ? GameArt.mix(accent, Color.WHITE, 0.3) : new Color(120, 116, 138, 150);
        if (enabled) {
            GameArt.glow(g, ix, iy, 26, accent, hov ? 0.4 : 0.24);
        }
        if (slot == 0) {
            GameArt.drawSwordIcon(g, ix, iy, 34, ic, 0.62);
        } else if (slot == 1) {
            GameArt.drawStarIcon(g, ix, iy, 16, ic);
            GameArt.drawStarIcon(g, ix + 13, iy - 11, 5, GameArt.alpha(ic, 0.8));
        } else if (slot == 2) {
            GameArt.drawShieldIcon(g, ix, iy, 32, ic);
        } else {
            GameArt.drawFlaskIcon(g, ix, iy, 32, ic);
        }

        GameArt.spaced(g, label, (float) (x + 66), (float) (y + 34), GameArt.sans(17, Font.BOLD), 2f,
            enabled ? GameArt.CREAM : new Color(136, 132, 154), 0, true);
        GameArt.text(g, sub, (float) (x + 66), (float) (y + 56), GameArt.sans(11, Font.BOLD),
            enabled ? GameArt.alpha(GameArt.mix(accent, new Color(238, 232, 246), 0.5), 0.9) : new Color(112, 108, 132, 150), 0, false);

        double kx = x + w - 18;
        double ky = y + 16;
        g.setColor(new Color(8, 8, 18, 220));
        g.fill(new Ellipse2D.Double(kx - 9, ky - 9, 18, 18));
        g.setColor(GameArt.alpha(enabled ? accent : new Color(120, 116, 138), 0.55));
        g.setStroke(new BasicStroke(1.1f));
        g.draw(new Ellipse2D.Double(kx - 9, ky - 9, 18, 18));
        GameArt.text(g, String.valueOf(slot + 1), (float) kx, (float) (ky + 4), GameArt.sans(10.5f, Font.BOLD),
            enabled ? GameArt.mix(accent, Color.WHITE, 0.45) : new Color(130, 126, 148), 1, false);
    }

    void drawPillGroup(Graphics2D g, double cx, double cy, String[] labels, Color[] colors) {
        Font f = GameArt.sans(10.5f, Font.BOLD);
        float tracking = 1.3f;
        double pillH = 24;
        double padX = 13;
        double gap = 8;
        double[] widths = new double[labels.length];
        double total = 0;
        for (int i = 0; i < labels.length; i++) {
            widths[i] = GameArt.spacedWidth(labels[i], f, tracking) + padX * 2;
            total += widths[i] + (i > 0 ? gap : 0);
        }
        double x = cx - total / 2;
        for (int i = 0; i < labels.length; i++) {
            Color c = colors[i % colors.length];
            double w = widths[i];
            double y = cy - pillH / 2;
            g.setColor(GameArt.alpha(c, 0.16));
            g.fill(new RoundRectangle2D.Double(x, y, w, pillH, pillH, pillH));
            g.setColor(GameArt.alpha(c, 0.62));
            g.setStroke(new BasicStroke(1.3f));
            g.draw(new RoundRectangle2D.Double(x, y, w, pillH, pillH, pillH));
            GameArt.spaced(g, labels[i], (float) (x + w / 2), (float) (cy + 3.8), f, tracking,
                GameArt.mix(c, Color.WHITE, 0.35), 1, false);
            x += w + gap;
        }
    }

    static String roman(int n) {
        return n <= 1 ? "I" : n == 2 ? "II" : n == 3 ? "III" : String.valueOf(n);
    }

    // ------------------------------------------------------------------ particles and effects

    void drawAmbient(Graphics2D g) {
        for (int i = 0; i < ambient.size(); i++) {
            drawParticle(g, ambient.get(i));
        }
    }

    void drawFx(Graphics2D g) {
        for (int i = 0; i < fx.size(); i++) {
            drawParticle(g, fx.get(i));
        }
        for (int i = 0; i < floats.size(); i++) {
            FloatText f = floats.get(i);
            double a = GameArt.clamp(f.life / (f.maxLife * 0.45), 0, 1);
            double grow = 0.8 + 0.2 * GameArt.clamp((f.maxLife - f.life) / 0.12, 0, 1);
            GameArt.text(g, f.text, (float) f.x, (float) f.y, GameArt.display((float) (f.size * grow), Font.BOLD),
                GameArt.alpha(GameArt.mix(f.color, Color.WHITE, 0.15), a), 1, true);
        }
    }

    void drawParticle(Graphics2D g, Particle p) {
        if (p.x < -40 || p.x > W + 40 || p.y < -60 || p.y > H + 60) {
            return;
        }
        double fade = GameArt.clamp(p.life / 0.8, 0, 1);
        if (p.kind == 1) {
            g.setStroke(new BasicStroke((float) Math.max(1.2, p.size * 0.5), GameArt.CAP, GameArt.JOIN));
            g.setColor(GameArt.alpha(p.color, 0.85 * fade));
            g.draw(new Line2D.Double(p.x, p.y, p.x - p.vx * 0.028, p.y - p.vy * 0.028));
        } else if (p.kind == 2) {
            GameArt.glow(g, p.x, p.y, p.size * 5.5, p.color, 0.30 * fade);
            g.setColor(GameArt.alpha(GameArt.mix(p.color, Color.WHITE, 0.35), 0.95 * fade));
            g.fill(new Ellipse2D.Double(p.x - p.size, p.y - p.size, p.size * 2, p.size * 2));
        } else {
            g.setColor(GameArt.alpha(p.color, 0.8 * fade));
            g.fill(new Ellipse2D.Double(p.x - p.size, p.y - p.size, p.size * 2, p.size * 2));
        }
    }

    static final class Particle {
        double x, y, vx, vy, life, maxLife, size, gravity, drag, wobble, seed;
        Color color;
        int kind;
    }

    static final class FloatText {
        double x, y, vy, life, maxLife, size;
        String text;
        Color color;
    }
}
