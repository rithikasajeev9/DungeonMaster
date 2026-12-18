import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * All content and small data models for Dungeon Master: Emberfall.
 * Kept in one file so the game stays easy to compile and run.
 */
final class GameData {
    private GameData() {
    }

    // ------------------------------------------------------------------ hero classes

    static final HeroClass[] CLASSES = {
        new HeroClass(0, "Warrior", "The Iron Oath", "The wall that walks.",
            "IRONHIDE", new String[] {"Guard blocks 80% of damage.", "Whirlwind hits for 26-34."},
            "Whirlwind", 120, 12, 17, 26, 34, 3, 0.80, 0.10,
            new Color(255, 112, 86), new Color(255, 186, 96), new Color(86, 30, 34)),
        new HeroClass(1, "Mage", "The Star-Touched", "Borrowed fire, sharper wit.",
            "STARFIRE", new String[] {"Starfire hits for 32-40.", "Guard blocks 60% of damage."},
            "Starfire", 86, 9, 13, 32, 40, 3, 0.60, 0.12,
            new Color(154, 132, 255), new Color(108, 214, 255), new Color(34, 26, 78)),
        new HeroClass(2, "Rogue", "The Quiet Blade", "First to smile, last to bleed.",
            "KILLER'S EYE", new String[] {"25% critical strike chance.", "Skills crit 20% more often."},
            "Thousand Cuts", 100, 11, 16, 24, 32, 3, 0.60, 0.25,
            new Color(72, 224, 180), new Color(164, 255, 214), new Color(14, 58, 64))
    };

    // ------------------------------------------------------------------ relics

    static final int R_EMBER_FANG = 0;
    static final int R_TITAN_SHARD = 1;
    static final int R_ECHO_HOURGLASS = 2;
    static final int R_CRIMSON_THORN = 3;
    static final int R_OWL_EYE = 4;
    static final int R_AEGIS_BLOOM = 5;
    static final int R_PHOENIX_FEATHER = 6;
    static final int R_STORM_LENS = 7;
    static final int R_LEECH_SIGIL = 8;

    static final Relic[] RELICS = {
        new Relic(R_EMBER_FANG, "Ember Fang", "Attack deals +3 damage.",
            "A fang torn from something that breathed fire.", 0, new Color(255, 142, 74)),
        new Relic(R_TITAN_SHARD, "Titan Shard", "+20 maximum health. Heal 20.",
            "Still warm from the heart of a fallen giant.", 1, new Color(116, 186, 255)),
        new Relic(R_ECHO_HOURGLASS, "Echo Hourglass", "+1 Skill charge.",
            "The sand falls upward when nobody is looking.", 2, new Color(182, 150, 255)),
        new Relic(R_CRIMSON_THORN, "Crimson Thorn", "Attack heals you for 3.",
            "It drinks first, then shares what it takes.", 3, new Color(255, 96, 120)),
        new Relic(R_OWL_EYE, "Owl's Eye", "+15% critical strike chance.",
            "It blinks only when you land the perfect blow.", 4, new Color(255, 208, 100)),
        new Relic(R_AEGIS_BLOOM, "Aegis Bloom", "Guard is 10% stronger and heals 5.",
            "A flower that opens only under raised shields.", 5, new Color(104, 224, 152)),
        new Relic(R_PHOENIX_FEATHER, "Phoenix Feather", "Once per run, survive a killing blow with 25% health.",
            "The flame goes out. The feather remembers.", 6, new Color(255, 128, 84)),
        new Relic(R_STORM_LENS, "Storm Lens", "Skill deals +8 damage.",
            "Lightning, neatly bottled and aimed.", 7, new Color(96, 224, 255)),
        new Relic(R_LEECH_SIGIL, "Leech Sigil", "Skill heals you for 6.",
            "A small promise written in someone else's blood.", 8, new Color(232, 112, 224))
    };

    static List<Relic> rewardChoices(Random rng, Hero hero) {
        List<Relic> pool = new ArrayList<>();
        for (Relic r : RELICS) {
            if (!hero.relics.contains(r)) {
                pool.add(r);
            }
        }
        Collections.shuffle(pool, rng);
        return new ArrayList<>(pool.subList(0, Math.min(3, pool.size())));
    }

    // ------------------------------------------------------------------ realms

    static final Realm[] REALMS = {
        library(),
        ghostShip(),
        cloudCity(),
        icePalace()
    };

    private static EnemyDef def(String name, int arch, int hp, int dmgMin, int dmgMax, int heavyMin, int heavyMax,
                                String attackName, String heavyName, String flavor, Color a, Color b, Color glow) {
        return new EnemyDef(name, arch, hp, dmgMin, dmgMax, heavyMin, heavyMax, attackName, heavyName, flavor, a, b, glow);
    }

    private static Realm library() {
        Realm r = new Realm();
        r.style = 0;
        r.name = "The Mystic Library";
        r.tagline = "Where stories go to be forgotten.";
        r.skyTop = new Color(10, 8, 30);
        r.skyMid = new Color(38, 22, 74);
        r.skyLow = new Color(92, 46, 98);
        r.accent = new Color(150, 112, 255);
        r.accent2 = new Color(84, 224, 214);
        r.fog = new Color(120, 96, 210);
        r.enemies = new EnemyDef[] {
            def("Skeleton Archivist", Enemy.ARCH_SKULL, 38, 7, 10, 12, 15,
                "Dusty Backhand", "Overdue Slash", "He has been shelving heroes for six hundred years.", new Color(214, 204, 184), new Color(86, 208, 196), new Color(80, 232, 214)),
            def("Rogue Sorcerer", Enemy.ARCH_SORCERER, 40, 7, 11, 13, 16,
                "Hex Bolt", "Forbidden Verse", "He turned a page he was told never to read.", new Color(92, 64, 178), new Color(238, 120, 220), new Color(232, 104, 240)),
            def("Ink Wraith", Enemy.ARCH_WRAITH, 52, 9, 12, 15, 18,
                "Drowning Ink", "Final Chapter", "Every crossed-out name in the margins, given shape.", new Color(48, 44, 112), new Color(70, 212, 224), new Color(72, 228, 232)),
            def("Gilded Golem", Enemy.ARCH_GOLEM, 58, 10, 13, 16, 19,
                "Gold Fist", "Tome Slam", "Its body is made of everything the library refused to lend.", new Color(152, 108, 48), new Color(246, 196, 98), new Color(255, 170, 70))
        };
        r.vault = new VaultEvent("The Living Grimoire", 0,
            "Its pages turn by themselves, whispering the names of those who never left this room.");
        r.taunts = new String[] {
            "Two doors. One promises blood, the other comfort. I promise nothing.",
            "Pick a card, little hero. I already know which one you fear.",
            "The house always wins. But please, do try your luck.",
            "I have buried a thousand heroes in these shelves. You may be the first to amuse me."
        };
        return r;
    }

    private static Realm ghostShip() {
        Realm r = new Realm();
        r.style = 1;
        r.name = "The Ghost Ship";
        r.tagline = "Her crew never learned to stop sailing.";
        r.skyTop = new Color(4, 10, 26);
        r.skyMid = new Color(12, 36, 58);
        r.skyLow = new Color(30, 82, 86);
        r.accent = new Color(112, 236, 204);
        r.accent2 = new Color(255, 204, 118);
        r.fog = new Color(72, 160, 150);
        r.enemies = new EnemyDef[] {
            def("Drowned Corsair", Enemy.ARCH_SKULL, 38, 7, 10, 12, 15,
                "Cutlass Swing", "Undertow", "Salt water still pours from the gaps in his armor.", new Color(112, 152, 146), new Color(122, 226, 190), new Color(102, 238, 198)),
            def("Spectral Gunner", Enemy.ARCH_SORCERER, 40, 8, 11, 13, 16,
                "Ghost Shot", "Powder Wraith", "His cannon fired its last shot a century ago. It is still angry.", new Color(34, 104, 106), new Color(150, 244, 192), new Color(122, 248, 208)),
            def("Kraken Spawn", Enemy.ARCH_BEAST, 54, 9, 13, 15, 18,
                "Tentacle Lash", "Deep Crush", "It thinks your ship looks like a very nice shell.", new Color(32, 116, 100), new Color(170, 118, 232), new Color(86, 236, 214)),
            def("Bone Navigator", Enemy.ARCH_WRAITH, 54, 10, 13, 16, 19,
                "Cold Compass", "Dead Reckoning", "He charts a course for the bottom of the sea.", new Color(48, 68, 94), new Color(142, 228, 196), new Color(132, 244, 204))
        };
        r.vault = new VaultEvent("The Tideheart Pearl", 1,
            "It rolls across the chart room floor, warm as a heartbeat, humming with the sea's hunger.");
        r.taunts = new String[] {
            "The sea keeps what it takes. I merely keep the ledger.",
            "A corsair's grave or a captain's fortune. Which shall it be?",
            "I would wish you calm waters, but I do so love a storm.",
            "The dead are restless tonight. They so rarely get visitors."
        };
        return r;
    }

    private static Realm cloudCity() {
        Realm r = new Realm();
        r.style = 2;
        r.name = "The Cloud City";
        r.tagline = "Above the storm, someone is still keeping score.";
        r.skyTop = new Color(24, 18, 64);
        r.skyMid = new Color(98, 48, 106);
        r.skyLow = new Color(244, 134, 98);
        r.accent = new Color(255, 184, 104);
        r.accent2 = new Color(146, 198, 255);
        r.fog = new Color(226, 150, 170);
        r.enemies = new EnemyDef[] {
            def("Storm Imp", Enemy.ARCH_GOBLIN, 36, 7, 10, 12, 15,
                "Static Bite", "Thunder Clap", "Small, loud, and charged with far too much lightning.", new Color(72, 116, 206), new Color(255, 212, 104), new Color(255, 228, 110)),
            def("Sky Sorcerer", Enemy.ARCH_SORCERER, 40, 8, 11, 13, 16,
                "Gale Bolt", "Tempest Call", "He collects thunderheads the way other people collect coins.", new Color(66, 62, 152), new Color(255, 174, 104), new Color(126, 206, 255)),
            def("Cloud Serpent", Enemy.ARCH_BEAST, 52, 9, 12, 15, 18,
                "Coil Strike", "Lightning Fang", "Its scales are white as dawn and twice as sharp.", new Color(196, 168, 222), new Color(255, 210, 130), new Color(255, 224, 120)),
            def("Clockwork Sentinel", Enemy.ARCH_GOLEM, 58, 10, 13, 16, 19,
                "Piston Punch", "Overdrive", "It has guarded this gate since before the clouds had names.", new Color(136, 110, 64), new Color(246, 190, 102), new Color(255, 172, 84))
        };
        r.vault = new VaultEvent("The Bottled Tempest", 2,
            "A tiny storm rages inside the glass. Lightning writes your name across the cork.");
        r.taunts = new String[] {
            "Mind the edge, little hero. It is a very long way down.",
            "One card tastes of gold. The other tastes of lightning. Choose quickly.",
            "Up here, even the gods need somewhere to stand.",
            "I do enjoy watching mortals climb. The falling is my favorite part."
        };
        return r;
    }

    private static Realm icePalace() {
        Realm r = new Realm();
        r.style = 3;
        r.name = "The Ice Palace";
        r.tagline = "Beautiful. Silent. Hungry.";
        r.skyTop = new Color(3, 9, 28);
        r.skyMid = new Color(8, 28, 60);
        r.skyLow = new Color(22, 76, 108);
        r.accent = new Color(112, 224, 255);
        r.accent2 = new Color(176, 140, 255);
        r.fog = new Color(112, 182, 232);
        r.enemies = new EnemyDef[] {
            def("Frostbound Knight", Enemy.ARCH_SKULL, 38, 7, 10, 12, 15,
                "Rime Blade", "Glacier Cleave", "His oath froze before his heart did.", new Color(150, 184, 212), new Color(112, 220, 250), new Color(128, 234, 255)),
            def("Rime Stalker", Enemy.ARCH_BEAST, 42, 8, 11, 13, 16,
                "Frozen Pounce", "Whiteout Fang", "You will hear it only after it has already struck.", new Color(172, 214, 236), new Color(144, 122, 232), new Color(150, 226, 255)),
            def("Ice Revenant", Enemy.ARCH_WRAITH, 52, 9, 12, 15, 18,
                "Shard Lash", "Soul Chill", "A king who traded his kingdom for one more winter.", new Color(34, 70, 116), new Color(118, 226, 252), new Color(128, 236, 255)),
            def("Glacial Golem", Enemy.ARCH_GOLEM, 58, 10, 13, 16, 19,
                "Ice Fist", "Avalanche", "It does not walk. The mountain simply moves aside.", new Color(64, 116, 160), new Color(150, 220, 250), new Color(130, 226, 255))
        };
        r.vault = new VaultEvent("The Frozen Crown", 3,
            "A circlet of clear ice sits on a velvet cushion. It is cold enough to burn.");
        r.taunts = new String[] {
            "It is warm where you are standing. That will not last.",
            "Two cards. One is a gift. One is a lesson.",
            "The cold is honest, at least. It always tells you exactly what it is.",
            "I have kept a throne empty for you. Do not make me sit in it myself."
        };
        return r;
    }

    static Enemy bossFor(Realm realm) {
        return new Enemy("The Dungeon Master", "Warden of the Ember Crown", Enemy.ARCH_BOSS,
            128, 12, 16, 22, 27, 3, "Scepter Slam", "Crown's Wrath",
            "He has watched every run before yours. He is smiling.",
            new Color(42, 30, 74), new Color(236, 184, 92), realm.accent, true);
    }
}

// ---------------------------------------------------------------------- hero class

final class HeroClass {
    final int id;
    final String name, title, tagline, passiveTitle, skillName;
    final String[] passiveLines;
    final int hp, atkMin, atkMax, skillMin, skillMax, charges;
    final double guard, crit;
    final Color color, glow, dark;

    HeroClass(int id, String name, String title, String tagline, String passiveTitle, String[] passiveLines,
              String skillName, int hp, int atkMin, int atkMax, int skillMin, int skillMax, int charges,
              double guard, double crit, Color color, Color glow, Color dark) {
        this.id = id;
        this.name = name;
        this.title = title;
        this.tagline = tagline;
        this.passiveTitle = passiveTitle;
        this.passiveLines = passiveLines;
        this.skillName = skillName;
        this.hp = hp;
        this.atkMin = atkMin;
        this.atkMax = atkMax;
        this.skillMin = skillMin;
        this.skillMax = skillMax;
        this.charges = charges;
        this.guard = guard;
        this.crit = crit;
        this.color = color;
        this.glow = glow;
        this.dark = dark;
    }
}

// ---------------------------------------------------------------------- relic

final class Relic {
    final int key, icon;
    final String name, desc, flavor;
    final Color color;

    Relic(int key, String name, String desc, String flavor, int icon, Color color) {
        this.key = key;
        this.name = name;
        this.desc = desc;
        this.flavor = flavor;
        this.icon = icon;
        this.color = color;
    }

    void apply(Hero h) {
        switch (key) {
            case GameData.R_EMBER_FANG:
                h.attackBonus += 3;
                break;
            case GameData.R_TITAN_SHARD:
                h.maxHealth += 20;
                h.heal(20);
                break;
            case GameData.R_ECHO_HOURGLASS:
                h.skillMax += 1;
                h.skill += 1;
                break;
            case GameData.R_CRIMSON_THORN:
                h.attackHeal += 3;
                break;
            case GameData.R_OWL_EYE:
                h.critBonus += 0.15;
                break;
            case GameData.R_AEGIS_BLOOM:
                h.guardBonus += 0.10;
                h.guardHeal += 5;
                break;
            case GameData.R_PHOENIX_FEATHER:
                h.phoenixFeather = true;
                break;
            case GameData.R_STORM_LENS:
                h.skillBonus += 8;
                break;
            case GameData.R_LEECH_SIGIL:
                h.skillHeal += 6;
                break;
            default:
                break;
        }
    }
}

// ---------------------------------------------------------------------- hero

final class Hero {
    final String name;
    final HeroClass cls;
    int health, maxHealth;
    double displayHealth;
    int potions = 2;
    int skill, skillMax;
    int attackBonus, skillBonus, attackHeal, skillHeal, guardHeal;
    double critBonus, guardBonus;
    boolean phoenixFeather, phoenixUsed;
    int enemiesSlain, relicsFound, vaultsOpened, gold, score;
    final List<Relic> relics = new ArrayList<>();

    Hero(String name, HeroClass cls) {
        this.name = name;
        this.cls = cls;
        this.maxHealth = cls.hp;
        this.health = cls.hp;
        this.displayHealth = cls.hp;
        this.skillMax = cls.charges;
        this.skill = cls.charges;
    }

    int rollAttack(Random rng) {
        return cls.atkMin + attackBonus + rng.nextInt(cls.atkMax - cls.atkMin + 1);
    }

    int rollSkill(Random rng) {
        return cls.skillMin + skillBonus + rng.nextInt(cls.skillMax - cls.skillMin + 1);
    }

    int attackMin() {
        return cls.atkMin + attackBonus;
    }

    int attackMax() {
        return cls.atkMax + attackBonus;
    }

    int skillMin() {
        return cls.skillMin + skillBonus;
    }

    int skillMax() {
        return cls.skillMax + skillBonus;
    }

    double attackCritChance() {
        return cls.crit + critBonus;
    }

    double skillCritChance() {
        return cls.crit + critBonus + (cls.id == 2 ? 0.20 : 0.0);
    }

    int critPercent() {
        return (int) Math.round(attackCritChance() * 100);
    }

    double guardPct() {
        return Math.min(0.85, cls.guard + guardBonus);
    }

    int guardPercent() {
        return (int) Math.round(guardPct() * 100);
    }

    int potionHeal() {
        return Math.max(24, (int) Math.round(maxHealth * 0.35));
    }

    int heal(int amount) {
        int before = health;
        health = Math.min(maxHealth, health + amount);
        return health - before;
    }

    void gainRelic(Relic r) {
        r.apply(this);
        relics.add(r);
        relicsFound = relics.size();
        displayHealth = health;
    }
}

// ---------------------------------------------------------------------- enemies

final class EnemyDef {
    final String name, attackName, heavyName, flavor;
    final int arch, hp, dmgMin, dmgMax, heavyMin, heavyMax;
    final Color a, b, glow;

    EnemyDef(String name, int arch, int hp, int dmgMin, int dmgMax, int heavyMin, int heavyMax,
             String attackName, String heavyName, String flavor, Color a, Color b, Color glow) {
        this.name = name;
        this.arch = arch;
        this.hp = hp;
        this.dmgMin = dmgMin;
        this.dmgMax = dmgMax;
        this.heavyMin = heavyMin;
        this.heavyMax = heavyMax;
        this.attackName = attackName;
        this.heavyName = heavyName;
        this.flavor = flavor;
        this.a = a;
        this.b = b;
        this.glow = glow;
    }

    Enemy spawn() {
        return new Enemy(name, null, arch, hp, dmgMin, dmgMax, heavyMin, heavyMax, 3,
            attackName, heavyName, flavor, a, b, glow, false);
    }
}

final class Enemy {
    static final int ARCH_SKULL = 0;
    static final int ARCH_SORCERER = 1;
    static final int ARCH_GOBLIN = 2;
    static final int ARCH_BEAST = 3;
    static final int ARCH_WRAITH = 4;
    static final int ARCH_GOLEM = 5;
    static final int ARCH_BOSS = 6;

    final String name, subtitle, attackName, heavyName, flavor;
    final int arch, maxHp, dmgMin, dmgMax, heavyMin, heavyMax, heavyEvery;
    final Color a, b, glow;
    final boolean boss;
    int hp;
    double displayHp;
    int turnCount;
    int nextDamage;
    boolean nextHeavy;
    String intentText;

    Enemy(String name, String subtitle, int arch, int maxHp, int dmgMin, int dmgMax, int heavyMin, int heavyMax,
          int heavyEvery, String attackName, String heavyName, String flavor, Color a, Color b, Color glow, boolean boss) {
        this.name = name;
        this.subtitle = subtitle;
        this.arch = arch;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.displayHp = maxHp;
        this.dmgMin = dmgMin;
        this.dmgMax = dmgMax;
        this.heavyMin = heavyMin;
        this.heavyMax = heavyMax;
        this.heavyEvery = heavyEvery;
        this.attackName = attackName;
        this.heavyName = heavyName;
        this.flavor = flavor;
        this.a = a;
        this.b = b;
        this.glow = glow;
        this.boss = boss;
    }

    void prepareIntent(Random rng) {
        nextHeavy = heavyEvery > 0 && (turnCount + 1) % heavyEvery == 0;
        nextDamage = nextHeavy
            ? heavyMin + rng.nextInt(heavyMax - heavyMin + 1)
            : dmgMin + rng.nextInt(dmgMax - dmgMin + 1);
        intentText = nextHeavy ? heavyName : attackName;
    }
}

// ---------------------------------------------------------------------- realm + vault

final class VaultEvent {
    final String name, whisper;
    final int art;

    VaultEvent(String name, int art, String whisper) {
        this.name = name;
        this.art = art;
        this.whisper = whisper;
    }
}

final class Realm {
    int style;
    String name, tagline;
    Color skyTop, skyMid, skyLow, accent, accent2, fog;
    EnemyDef[] enemies;
    VaultEvent vault;
    String[] taunts;

    Enemy enemyForFloor(Random rng, int floor) {
        int index = floor <= 1 ? rng.nextInt(2) : 2 + rng.nextInt(2);
        return enemies[index].spawn();
    }

    String randomTaunt(Random rng) {
        return taunts[rng.nextInt(taunts.length)];
    }
}
