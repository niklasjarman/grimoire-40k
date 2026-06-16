package com.grimoire.grimoire40k.seeder;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final Driver driver;

    @Value("${spring.data.neo4j.database:neo4j}")
    private String database;

    @Autowired
    public DataSeeder(Driver driver) {
        this.driver = driver;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seed() {
        try (Session session = driver.session(org.neo4j.driver.SessionConfig.forDatabase(database))) {
            long count = session.run("MATCH (n:Character) RETURN count(n) AS c")
                    .single().get("c").asLong();
            if (count == 0) {
                log.info("Seeding Horus Heresy knowledge graph...");
                seedFactions(session);
                seedPlanets(session);
                seedLegions(session);
                seedCharacters(session);
                seedEvents(session);
                seedRelationships(session);
                log.info("Seeding complete.");
            } else {
                log.info("Graph already seeded ({} characters found), skipping.", count);
            }
            seedImageUrls(session);
        }
    }

    private void setImage(Session session, String label, String name, String url) {
        session.run(
            "MATCH (n:" + label + " {name: $name}) SET n.imageUrl = $url",
            Map.of("name", name, "url", url)
        );
    }

    private void seedImageUrls(Session session) {
        // Character portraits
        setImage(session, "Character", "Horus Lupercal",    "https://static.wikia.nocookie.net/warhammer40k/images/e/ed/Warmaster_Horus_Remembrancer_Sketch.jpg/revision/latest?cb=20150816012256");
        setImage(session, "Character", "Lion El'Jonson",    "https://static.wikia.nocookie.net/warhammer40k/images/7/73/LionElJonsonWolfBladeMini.jpg/revision/latest?cb=20230324161910");
        setImage(session, "Character", "Fulgrim",           "https://static.wikia.nocookie.net/warhammer40k/images/d/dd/Fulgrim_Ancient_Sketch.jpg/revision/latest?cb=20150206220501");
        setImage(session, "Character", "Perturabo",         "https://static.wikia.nocookie.net/warhammer40k/images/a/ab/Primarchs_Perturabo_coverart.png/revision/latest?cb=20161119114321");
        setImage(session, "Character", "Jaghatai Khan",     "https://static.wikia.nocookie.net/warhammer40k/images/8/8e/JaghataiKhanPencil.jpg/revision/latest?cb=20190325202836");
        setImage(session, "Character", "Leman Russ",        "https://static.wikia.nocookie.net/warhammer40k/images/c/cc/Leman_Russ.jpg/revision/latest?cb=20160525204059");
        setImage(session, "Character", "Rogal Dorn",        "https://static.wikia.nocookie.net/warhammer40k/images/9/94/Rogal_Dorn_sketch.jpg/revision/latest?cb=20140410020309");
        setImage(session, "Character", "Konrad Curze",      "https://static.wikia.nocookie.net/warhammer40k/images/2/29/Night_Haunter_8th_Ed.jpg/revision/latest?cb=20170814071135");
        setImage(session, "Character", "Sanguinius",        "https://static.wikia.nocookie.net/warhammer40k/images/7/7c/Sanguinius_Sketch_HH8.png/revision/latest?cb=20190228081314");
        setImage(session, "Character", "Ferrus Manus",      "https://static.wikia.nocookie.net/warhammer40k/images/8/81/Ferrus_Manus_sketch.jpg/revision/latest?cb=20131031081150");
        setImage(session, "Character", "Roboute Guilliman", "https://static.wikia.nocookie.net/warhammer40k/images/4/45/Roboute_Guilliman_Avenging_Son.png/revision/latest?cb=20160919055552");
        setImage(session, "Character", "Lorgar",            "https://static.wikia.nocookie.net/warhammer40k/images/b/b4/Aurelian.jpg/revision/latest?cb=20120304205554");
        setImage(session, "Character", "Vulkan",            "https://static.wikia.nocookie.net/warhammer40k/images/0/07/Primarch_Vulkan.jpg/revision/latest?cb=20171026195053");
        setImage(session, "Character", "Corvus Corax",      "https://static.wikia.nocookie.net/warhammer40k/images/d/df/Corvus_Corax.jpg/revision/latest?cb=20160528134728");
        setImage(session, "Character", "Magnus the Red",    "https://static.wikia.nocookie.net/warhammer40k/images/7/7b/Magnus-1.jpg/revision/latest?cb=20161205070527");
        setImage(session, "Character", "Mortarion",         "https://static.wikia.nocookie.net/warhammer40k/images/9/9f/Mortarion%2C_Prince_of_Decay.jpg/revision/latest?cb=20110312202131");
        setImage(session, "Character", "Alpharius",         "https://static.wikia.nocookie.net/warhammer40k/images/a/a5/Alpharius_Pythian_Scales.jpg/revision/latest?cb=20140410023824");
        setImage(session, "Character", "Angron",            "https://static.wikia.nocookie.net/warhammer40k/images/6/6a/Daemon_Prince_Angron_by_Alex_Boyd.jpg/revision/latest?cb=20130116014233");
        setImage(session, "Character", "The Emperor",       "https://static.wikia.nocookie.net/warhammer40k/images/4/46/Emperor_Great_Crusade.jpg/revision/latest?cb=20161112112156");

        // Legion heraldry
        setImage(session, "Legion", "Dark Angels",        "https://static.wikia.nocookie.net/warhammer40k/images/9/9c/DAB3.jpg/revision/latest?cb=20160103051635");
        setImage(session, "Legion", "Emperor's Children", "https://static.wikia.nocookie.net/warhammer40k/images/6/64/EmperorsChildrenArmourial.png/revision/latest?cb=20170813041500");
        setImage(session, "Legion", "Iron Warriors",      "https://static.wikia.nocookie.net/warhammer40k/images/c/c0/IronWarriorsArmourial.png/revision/latest?cb=20170814065852");
        setImage(session, "Legion", "White Scars",        "https://static.wikia.nocookie.net/warhammer40k/images/e/e2/WS_Shoulder_Plate.png/revision/latest?cb=20160306102920");
        setImage(session, "Legion", "Space Wolves",       "https://static.wikia.nocookie.net/warhammer40k/images/e/e5/Space_Wolves_Livery.jpg/revision/latest?cb=20110305084412");
        setImage(session, "Legion", "Imperial Fists",     "https://static.wikia.nocookie.net/warhammer40k/images/a/a3/IF_Shoulder_Pad_2.jpg/revision/latest?cb=20181125055310");
        setImage(session, "Legion", "Night Lords",        "https://static.wikia.nocookie.net/warhammer40k/images/5/54/NightLordsArmourial.png/revision/latest?cb=20170814015900");
        setImage(session, "Legion", "Blood Angels",       "https://static.wikia.nocookie.net/warhammer40k/images/d/d1/Blood_Angels_Livery.jpg/revision/latest?cb=20220207032425");
        setImage(session, "Legion", "Iron Hands",         "https://static.wikia.nocookie.net/warhammer40k/images/b/b2/Iron_Hands_Livery.jpg/revision/latest?cb=20150901172452");
        setImage(session, "Legion", "World Eaters",       "https://static.wikia.nocookie.net/warhammer40k/images/b/b1/WorldEatersIcon.jpg/revision/latest?cb=20120915224004");
        setImage(session, "Legion", "Ultramarines",       "https://static.wikia.nocookie.net/warhammer40k/images/2/2d/Ultramarines_Livery.jpg/revision/latest?cb=20160501032216");
        setImage(session, "Legion", "Word Bearers",       "https://static.wikia.nocookie.net/warhammer40k/images/6/66/WordBearersArmourial.png/revision/latest?cb=20170813043044");
        setImage(session, "Legion", "Salamanders",        "https://static.wikia.nocookie.net/warhammer40k/images/2/25/Salamanders_Chapter_Livery.jpg/revision/latest?cb=20161118072946");
        setImage(session, "Legion", "Raven Guard",        "https://static.wikia.nocookie.net/warhammer40k/images/c/ca/RavenGuardChapter.jpg/revision/latest?cb=20111203004542");
        setImage(session, "Legion", "Thousand Sons",      "https://static.wikia.nocookie.net/warhammer40k/images/8/81/Thousand_Sons_Post-Heresy_Armoral.png/revision/latest?cb=20210415205803");
        setImage(session, "Legion", "Sons of Horus",      "https://static.wikia.nocookie.net/warhammer40k/images/5/51/Sons_of_Horus_Badge-2.png/revision/latest?cb=20110314172543");
        setImage(session, "Legion", "Death Guard",        "https://static.wikia.nocookie.net/warhammer40k/images/2/2f/DeathGuardBadge.png/revision/latest?cb=20190111222147");
        setImage(session, "Legion", "Alpha Legion",       "https://static.wikia.nocookie.net/warhammer40k/images/f/f4/Alpha_Legion_Heretic_Armorial.png/revision/latest?cb=20180709221710");
        log.info("Image URLs applied to {} characters and 18 legions.", 19);
    }

    private void merge(Session session, String label, String name, Map<String, Object> props) {
        StringBuilder sb = new StringBuilder("MERGE (n:").append(label).append(" {name: $name}) SET ");
        props.forEach((k, v) -> sb.append("n.").append(k).append(" = $").append(k).append(", "));
        String cypher = sb.substring(0, sb.length() - 2);
        var params = new java.util.HashMap<String, Object>(props);
        params.put("name", name);
        session.run(cypher, params);
    }

    private void rel(Session session, String fromLabel, String fromName,
                     String relType, String toLabel, String toName) {
        String cypher = "MATCH (a:" + fromLabel + " {name: $from}), (b:" + toLabel + " {name: $to}) " +
                        "MERGE (a)-[:" + relType + "]->(b)";
        session.run(cypher, Map.of("from", fromName, "to", toName));
    }

    private void seedFactions(Session session) {
        merge(session, "Faction", "Warmaster's Host", Map.of("side", "traitor"));
        merge(session, "Faction", "Imperium of Man",  Map.of("side", "loyalist"));
        merge(session, "Faction", "Chaos",            Map.of("side", "traitor"));
    }

    private void seedPlanets(Session session) {
        merge(session, "Planet", "Terra",         Map.of("system", "Sol",            "significance", "Seat of the Emperor and the Imperium of Man"));
        merge(session, "Planet", "Isstvan III",   Map.of("system", "Isstvan",        "significance", "Site of Horus's first open act of rebellion"));
        merge(session, "Planet", "Isstvan V",     Map.of("system", "Isstvan",        "significance", "Site of the Drop Site Massacre, one of the greatest betrayals in history"));
        merge(session, "Planet", "Prospero",      Map.of("system", "Prospero",       "significance", "Homeworld of the Thousand Sons, razed by the Space Wolves"));
        merge(session, "Planet", "Calth",         Map.of("system", "Ultramar",       "significance", "Ultramarines world annihilated by a Word Bearers surprise attack"));
        merge(session, "Planet", "Ullanor",       Map.of("system", "Ullanor",        "significance", "Site of the Triumph where Horus was named Warmaster"));
        merge(session, "Planet", "Macragge",      Map.of("system", "Ultramar",       "significance", "Fortress-world of the Ultramarines and seat of Roboute Guilliman"));
        merge(session, "Planet", "Fenris",        Map.of("system", "Fenris",         "significance", "Death world homeworld of the Space Wolves"));
        merge(session, "Planet", "Medusa",        Map.of("system", "Medusa",         "significance", "Hostile homeworld of the Iron Hands Legion"));
        merge(session, "Planet", "Deliverance",   Map.of("system", "Kiavahr",        "significance", "Moon-fortress homeworld of the Raven Guard"));
        merge(session, "Planet", "Nocturne",      Map.of("system", "Nocturne",       "significance", "Volcanic homeworld of the Salamanders"));
        merge(session, "Planet", "Barbarus",      Map.of("system", "Barbarus",       "significance", "Toxic death world that spawned Mortarion and the Death Guard"));
        merge(session, "Planet", "Nostramo",      Map.of("system", "Nostramo",       "significance", "Hive world homeworld of the Night Lords, destroyed by Konrad Curze himself"));
        merge(session, "Planet", "Signus Prime",  Map.of("system", "Signus Cluster", "significance", "Where the Blood Angels were lured into a trap and assailed by Chaos daemons"));
        merge(session, "Planet", "Colchis",       Map.of("system", "Colchis",        "significance", "Theocratic homeworld of the Word Bearers and Lorgar"));
    }

    private void seedLegions(Session session) {
        merge(session, "Legion", "Dark Angels",        Map.of("number", 1,  "primarch", "Lion El'Jonson",       "allegiance", "loyalist"));
        merge(session, "Legion", "Emperor's Children", Map.of("number", 3,  "primarch", "Fulgrim",              "allegiance", "traitor"));
        merge(session, "Legion", "Iron Warriors",      Map.of("number", 4,  "primarch", "Perturabo",            "allegiance", "traitor"));
        merge(session, "Legion", "White Scars",        Map.of("number", 5,  "primarch", "Jaghatai Khan",        "allegiance", "loyalist"));
        merge(session, "Legion", "Space Wolves",       Map.of("number", 6,  "primarch", "Leman Russ",           "allegiance", "loyalist"));
        merge(session, "Legion", "Imperial Fists",     Map.of("number", 7,  "primarch", "Rogal Dorn",           "allegiance", "loyalist"));
        merge(session, "Legion", "Night Lords",        Map.of("number", 8,  "primarch", "Konrad Curze",         "allegiance", "traitor"));
        merge(session, "Legion", "Blood Angels",       Map.of("number", 9,  "primarch", "Sanguinius",           "allegiance", "loyalist"));
        merge(session, "Legion", "Iron Hands",         Map.of("number", 10, "primarch", "Ferrus Manus",         "allegiance", "loyalist"));
        merge(session, "Legion", "World Eaters",       Map.of("number", 12, "primarch", "Angron",               "allegiance", "traitor"));
        merge(session, "Legion", "Ultramarines",       Map.of("number", 13, "primarch", "Roboute Guilliman",    "allegiance", "loyalist"));
        merge(session, "Legion", "Word Bearers",       Map.of("number", 17, "primarch", "Lorgar",               "allegiance", "traitor"));
        merge(session, "Legion", "Salamanders",        Map.of("number", 18, "primarch", "Vulkan",               "allegiance", "loyalist"));
        merge(session, "Legion", "Raven Guard",        Map.of("number", 19, "primarch", "Corvus Corax",         "allegiance", "loyalist"));
        merge(session, "Legion", "Thousand Sons",      Map.of("number", 15, "primarch", "Magnus the Red",       "allegiance", "traitor"));
        merge(session, "Legion", "Sons of Horus",      Map.of("number", 16, "primarch", "Horus Lupercal",       "allegiance", "traitor"));
        merge(session, "Legion", "Death Guard",        Map.of("number", 14, "primarch", "Mortarion",            "allegiance", "traitor"));
        merge(session, "Legion", "Alpha Legion",       Map.of("number", 20, "primarch", "Alpharius",            "allegiance", "unknown"));
    }

    private void seedCharacters(Session session) {
        merge(session, "Character", "Horus Lupercal",      Map.of("title", "Warmaster, Primarch of the Sons of Horus",    "status", "traitor",  "description", "Once the Emperor's most beloved son and greatest general, Horus was corrupted by Chaos and led half the Legiones Astartes in open rebellion against the Imperium."));
        merge(session, "Character", "Lion El'Jonson",      Map.of("title", "Primarch of the Dark Angels",                 "status", "loyalist", "description", "The Lion, primarch of the First Legion, held the Imperium's eastern reaches during the Heresy. His true fate remains shrouded in mystery."));
        merge(session, "Character", "Fulgrim",             Map.of("title", "The Phoenician, Primarch of the Emperor's Children", "status", "traitor", "description", "Seduced by the daemon within the Laer blade, Fulgrim fell to Slaanesh and led his Legion into hedonistic excess and betrayal."));
        merge(session, "Character", "Perturabo",           Map.of("title", "Lord of Iron, Primarch of the Iron Warriors", "status", "traitor",  "description", "Embittered by centuries of thankless siege warfare, Perturabo turned against the Emperor, lending his formidable genius for fortification and destruction to Horus."));
        merge(session, "Character", "Jaghatai Khan",       Map.of("title", "The Warhawk, Primarch of the White Scars",    "status", "loyalist", "description", "The Khan led his swift riders in a war of shadows during the Heresy, his allegiance long uncertain before he ultimately stood with the Imperium."));
        merge(session, "Character", "Leman Russ",          Map.of("title", "The Wolf King, Primarch of the Space Wolves", "status", "loyalist", "description", "The Emperor's executioner, Leman Russ razed Prospero under Imperial orders and fought savage running battles against the Night Lords."));
        merge(session, "Character", "Rogal Dorn",          Map.of("title", "Praetorian of Terra, Primarch of the Imperial Fists", "status", "loyalist", "description", "The Praetorian of Terra, Rogal Dorn fortified the Imperial Palace and led the defence of Terra against Horus's vast host."));
        merge(session, "Character", "Konrad Curze",        Map.of("title", "The Night Haunter, Primarch of the Night Lords", "status", "traitor", "description", "A brooding, prophetic terror-lord, Konrad Curze ruled by fear. He waged vicious campaigns against loyalist worlds before his eventual assassination."));
        merge(session, "Character", "Sanguinius",          Map.of("title", "The Great Angel, Primarch of the Blood Angels", "status", "loyalist", "description", "The most beloved of all primarchs, Sanguinius fell at the Siege of Terra, slain by Horus himself aboard the Vengeful Spirit."));
        merge(session, "Character", "Ferrus Manus",        Map.of("title", "The Gorgon, Primarch of the Iron Hands",      "status", "loyalist", "description", "Slain at the Drop Site Massacre on Isstvan V, Ferrus Manus was beheaded by Fulgrim — once his closest brother — in a moment of bitter betrayal."));
        merge(session, "Character", "Roboute Guilliman",   Map.of("title", "Lord of Ultramar, Primarch of the Ultramarines", "status", "loyalist", "description", "The Avenging Son, Guilliman held Ultramar against the Shadow Crusade and later compiled the Codex Astartes to prevent future civil war."));
        merge(session, "Character", "Lorgar",              Map.of("title", "Urizen, Primarch of the Word Bearers",        "status", "traitor",  "description", "The first primarch to fall, Lorgar embraced Chaos worship and secretly orchestrated the entire Horus Heresy, turning his brother Horus to darkness."));
        merge(session, "Character", "Vulkan",              Map.of("title", "The Forge Father, Primarch of the Salamanders", "status", "loyalist", "description", "Believed slain at the Drop Site Massacre, Vulkan was in fact a Perpetual — immortal and unkillable — enduring harrowing captivity before returning to the fight."));
        merge(session, "Character", "Corvus Corax",        Map.of("title", "The Raven Lord, Primarch of the Raven Guard", "status", "loyalist", "description", "Barely escaping the slaughter at Isstvan V, Corvus Corax led his shattered Legion in guerrilla warfare and sabotage campaigns against the traitors."));
        merge(session, "Character", "Magnus the Red",      Map.of("title", "The Crimson King, Primarch of the Thousand Sons", "status", "traitor", "description", "A towering psyker and scholar, Magnus inadvertently broke the wards of the Webway and was condemned. He later threw in his lot with Chaos rather than face execution."));
        merge(session, "Character", "Mortarion",           Map.of("title", "The Death Lord, Primarch of the Death Guard",  "status", "traitor",  "description", "The Death Lord led his Legion into the embrace of Nurgle after their fleet was becalmed in the Warp. He emerged as a Daemon Primarch of pestilence."));
        merge(session, "Character", "Alpharius",           Map.of("title", "The Hydra, Primarch of the Alpha Legion",     "status", "unknown",  "description", "The most secretive of all primarchs, Alpharius and his twin Omegon served inscrutable agendas during the Heresy — their true allegiance remains disputed."));
        merge(session, "Character", "Angron",              Map.of("title", "The Red Angel, Primarch of the World Eaters", "status", "traitor",  "description", "Enslaved by the Butcher's Nails implanted in his skull, Angron was a being of pure rage. He led his World Eaters into a frenzied crusade of slaughter for Horus."));
        merge(session, "Character", "The Emperor",         Map.of("title", "Master of Mankind, God-Emperor of Humanity",   "status", "loyalist", "description", "The immortal ruler of the Imperium, the Emperor fought Horus personally aboard the Vengeful Spirit. He slew his corrupted son but was mortally wounded, interred forever on the Golden Throne."));
    }

    private void seedEvents(Session session) {
        merge(session, "Event", "Triumph of Ullanor",         Map.of("dateInLore", "000.M31", "description", "The Emperor's greatest victory against the Ork empire of Urlakka. At its conclusion Horus was elevated to Warmaster, setting the stage for his eventual corruption.", "outcome", "Horus named Warmaster of the Imperium"));
        merge(session, "Event", "Isstvan III Atrocity",       Map.of("dateInLore", "006.M31", "description", "Horus purged the loyalist elements of his own Legion and those of four allied Legions with a devastating virus bombardment, his first open act of rebellion.", "outcome", "Loyalist Marines annihilated; Heresy begins in earnest"));
        merge(session, "Event", "Drop Site Massacre",         Map.of("dateInLore", "007.M31", "description", "Three loyalist Legions — Iron Hands, Salamanders, and Raven Guard — were lured to Isstvan V and ambushed by seven traitor Legions concealed on the drop site. A catastrophic betrayal that nearly destroyed three Legions.", "outcome", "Iron Hands, Salamanders, and Raven Guard decimated; Ferrus Manus slain"));
        merge(session, "Event", "Burning of Prospero",        Map.of("dateInLore", "004.M31", "description", "The Space Wolves descended on the Thousand Sons' homeworld of Prospero under Imperial sanction, punishing Magnus for breaching the edict of Nikaea and shattering the wards of the Webway.", "outcome", "Prospero razed; Thousand Sons forced into Chaos allegiance"));
        merge(session, "Event", "Battle of Calth",            Map.of("dateInLore", "007.M31", "description", "The Word Bearers launched a surprise attack on Calth during what the Ultramarines believed to be a joint muster, raining orbital fire on the planet and unleashing daemonic forces.", "outcome", "Calth devastated; Word Bearers driven underground; war continues beneath the surface"));
        merge(session, "Event", "Battle of Signus Prime",     Map.of("dateInLore", "008.M31", "description", "Horus diverted the Blood Angels to the Signus Cluster on a false mission, where the Legion was ambushed by a vast daemonic host in an attempt to corrupt Sanguinius.", "outcome", "Sanguinius resisted corruption; Blood Angels survived but were delayed from reaching Terra"));
        merge(session, "Event", "Battle of the Alaxxes Nebula", Map.of("dateInLore", "007.M31", "description", "The Space Wolves, withdrawing from Prospero, were pursued and brought to battle by Konrad Curze and the Night Lords in the void of the Alaxxes Nebula.", "outcome", "Brutal void engagement; Space Wolves forced to scatter and regroup"));
        merge(session, "Event", "Shadow Crusade",             Map.of("dateInLore", "007.M31", "description", "Lorgar and Angron led the Word Bearers and World Eaters on a rampage through Ultramar, slaughtering worlds to summon a massive Ruinstorm to cut the galaxy in two and isolate Terra.", "outcome", "Ultramar ravaged; the Ruinstorm isolated Terra from the rest of the galaxy"));
        merge(session, "Event", "Siege of Terra",             Map.of("dateInLore", "014.M31", "description", "Horus's vast host besieged the Imperial Palace on Terra for fifty-five days. The greatest fortification in human history held against the full fury of the traitor Legions.", "outcome", "Traitor forces breached the Palace walls; Horus lowered his shields, inviting final confrontation"));
        merge(session, "Event", "Death of Horus",             Map.of("dateInLore", "014.M31", "description", "The Emperor teleported aboard the Warmaster's flagship, the Vengeful Spirit. Sanguinius was slain by Horus. The Emperor then confronted and destroyed Horus utterly — but was himself mortally wounded and interred on the Golden Throne.", "outcome", "Horus destroyed; Emperor enthroned; Heresy ends; traitor Legions flee into the Eye of Terror"));
    }

    private void seedRelationships(Session session) {
        // COMMANDS — Characters command their Legions
        rel(session, "Character", "Horus Lupercal",    "COMMANDS", "Legion", "Sons of Horus");
        rel(session, "Character", "Lion El'Jonson",    "COMMANDS", "Legion", "Dark Angels");
        rel(session, "Character", "Fulgrim",           "COMMANDS", "Legion", "Emperor's Children");
        rel(session, "Character", "Perturabo",         "COMMANDS", "Legion", "Iron Warriors");
        rel(session, "Character", "Jaghatai Khan",     "COMMANDS", "Legion", "White Scars");
        rel(session, "Character", "Leman Russ",        "COMMANDS", "Legion", "Space Wolves");
        rel(session, "Character", "Rogal Dorn",        "COMMANDS", "Legion", "Imperial Fists");
        rel(session, "Character", "Konrad Curze",      "COMMANDS", "Legion", "Night Lords");
        rel(session, "Character", "Sanguinius",        "COMMANDS", "Legion", "Blood Angels");
        rel(session, "Character", "Ferrus Manus",      "COMMANDS", "Legion", "Iron Hands");
        rel(session, "Character", "Roboute Guilliman", "COMMANDS", "Legion", "Ultramarines");
        rel(session, "Character", "Lorgar",            "COMMANDS", "Legion", "Word Bearers");
        rel(session, "Character", "Vulkan",            "COMMANDS", "Legion", "Salamanders");
        rel(session, "Character", "Corvus Corax",      "COMMANDS", "Legion", "Raven Guard");
        rel(session, "Character", "Magnus the Red",    "COMMANDS", "Legion", "Thousand Sons");
        rel(session, "Character", "Mortarion",         "COMMANDS", "Legion", "Death Guard");
        rel(session, "Character", "Alpharius",         "COMMANDS", "Legion", "Alpha Legion");
        rel(session, "Character", "Angron",            "COMMANDS", "Legion", "World Eaters");

        // SIDED_WITH — Legions pick a side
        String[] loyalistLegions = {"Dark Angels", "White Scars", "Space Wolves", "Imperial Fists", "Blood Angels", "Iron Hands", "Ultramarines", "Salamanders", "Raven Guard"};
        String[] traitorLegions  = {"Emperor's Children", "Iron Warriors", "Night Lords", "World Eaters", "Word Bearers", "Sons of Horus", "Death Guard", "Thousand Sons"};
        for (String l : loyalistLegions) rel(session, "Legion", l, "SIDED_WITH", "Faction", "Imperium of Man");
        for (String l : traitorLegions)  rel(session, "Legion", l, "SIDED_WITH", "Faction", "Warmaster's Host");
        rel(session, "Legion", "Alpha Legion", "SIDED_WITH", "Faction", "Warmaster's Host");

        // PART_OF — Legions belong to a broader faction
        for (String l : loyalistLegions) rel(session, "Legion", l, "PART_OF", "Faction", "Imperium of Man");
        for (String l : traitorLegions)  rel(session, "Legion", l, "PART_OF", "Faction", "Chaos");
        rel(session, "Legion", "Alpha Legion", "PART_OF", "Faction", "Warmaster's Host");

        // FOUGHT_IN — Characters fought in events
        String[] isstvanIII  = {"Horus Lupercal", "Fulgrim", "Angron", "Mortarion", "Perturabo", "Lorgar", "Konrad Curze"};
        String[] isstvanV    = {"Horus Lupercal", "Fulgrim", "Perturabo", "Mortarion", "Angron", "Lorgar", "Ferrus Manus", "Corvus Corax", "Vulkan"};
        String[] prospero    = {"Leman Russ", "Magnus the Red"};
        String[] calth       = {"Lorgar", "Roboute Guilliman"};
        String[] signus      = {"Sanguinius"};
        String[] alaxxes     = {"Leman Russ", "Konrad Curze"};
        String[] shadow      = {"Lorgar", "Angron", "Roboute Guilliman"};
        String[] siegeTerra  = {"Horus Lupercal", "Sanguinius", "Rogal Dorn", "Roboute Guilliman", "Perturabo", "Angron", "Mortarion", "Konrad Curze", "The Emperor"};
        String[] deathHorus  = {"Horus Lupercal", "Sanguinius", "The Emperor"};
        String[] ullanor     = {"Horus Lupercal", "The Emperor"};

        for (String c : ullanor)    rel(session, "Character", c, "FOUGHT_IN", "Event", "Triumph of Ullanor");
        for (String c : isstvanIII) rel(session, "Character", c, "FOUGHT_IN", "Event", "Isstvan III Atrocity");
        for (String c : isstvanV)   rel(session, "Character", c, "FOUGHT_IN", "Event", "Drop Site Massacre");
        for (String c : prospero)   rel(session, "Character", c, "FOUGHT_IN", "Event", "Burning of Prospero");
        for (String c : calth)      rel(session, "Character", c, "FOUGHT_IN", "Event", "Battle of Calth");
        for (String c : signus)     rel(session, "Character", c, "FOUGHT_IN", "Event", "Battle of Signus Prime");
        for (String c : alaxxes)    rel(session, "Character", c, "FOUGHT_IN", "Event", "Battle of the Alaxxes Nebula");
        for (String c : shadow)     rel(session, "Character", c, "FOUGHT_IN", "Event", "Shadow Crusade");
        for (String c : siegeTerra) rel(session, "Character", c, "FOUGHT_IN", "Event", "Siege of Terra");
        for (String c : deathHorus) rel(session, "Character", c, "FOUGHT_IN", "Event", "Death of Horus");

        // TOOK_PLACE_ON — Events are tied to planets
        rel(session, "Event", "Triumph of Ullanor",           "TOOK_PLACE_ON", "Planet", "Ullanor");
        rel(session, "Event", "Isstvan III Atrocity",         "TOOK_PLACE_ON", "Planet", "Isstvan III");
        rel(session, "Event", "Drop Site Massacre",           "TOOK_PLACE_ON", "Planet", "Isstvan V");
        rel(session, "Event", "Burning of Prospero",          "TOOK_PLACE_ON", "Planet", "Prospero");
        rel(session, "Event", "Battle of Calth",              "TOOK_PLACE_ON", "Planet", "Calth");
        rel(session, "Event", "Battle of Signus Prime",       "TOOK_PLACE_ON", "Planet", "Signus Prime");
        rel(session, "Event", "Siege of Terra",               "TOOK_PLACE_ON", "Planet", "Terra");
        rel(session, "Event", "Death of Horus",               "TOOK_PLACE_ON", "Planet", "Terra");

        // BETRAYED — the personal betrayals
        rel(session, "Character", "Horus Lupercal", "BETRAYED", "Character", "Ferrus Manus");
        rel(session, "Character", "Horus Lupercal", "BETRAYED", "Character", "Sanguinius");
        rel(session, "Character", "Horus Lupercal", "BETRAYED", "Character", "The Emperor");
        rel(session, "Character", "Fulgrim",        "BETRAYED", "Character", "Ferrus Manus");
        rel(session, "Character", "Lorgar",         "BETRAYED", "Character", "Roboute Guilliman");
        rel(session, "Character", "Magnus the Red", "BETRAYED", "Character", "The Emperor");

        // ALLIED_WITH — key alliances
        String[][] alliances = {
            {"Horus Lupercal", "Fulgrim"},
            {"Horus Lupercal", "Perturabo"},
            {"Horus Lupercal", "Angron"},
            {"Horus Lupercal", "Mortarion"},
            {"Horus Lupercal", "Lorgar"},
            {"Horus Lupercal", "Konrad Curze"},
            {"Lorgar",         "Angron"},
            {"Leman Russ",     "Rogal Dorn"},
            {"Sanguinius",     "Rogal Dorn"},
            {"Roboute Guilliman", "Rogal Dorn"},
        };
        for (String[] pair : alliances) {
            rel(session, "Character", pair[0], "ALLIED_WITH", "Character", pair[1]);
            rel(session, "Character", pair[1], "ALLIED_WITH", "Character", pair[0]);
        }
    }
}
