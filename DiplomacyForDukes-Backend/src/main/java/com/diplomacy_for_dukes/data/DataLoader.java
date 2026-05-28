package com.diplomacy_for_dukes.data;

import com.diplomacy_for_dukes.enteties.game.Empire;
import com.diplomacy_for_dukes.enteties.game.Supply;
import com.diplomacy_for_dukes.enteties.auth.User;
import com.diplomacy_for_dukes.enteties.game.Zone;
import com.diplomacy_for_dukes.enteties.game.enums.RoleName;
import com.diplomacy_for_dukes.enteties.game.enums.TypeZone;
import com.diplomacy_for_dukes.repository.EmpireRepository;
import com.diplomacy_for_dukes.repository.SupplyRepository;
import com.diplomacy_for_dukes.repository.UserRepository;
import com.diplomacy_for_dukes.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EmpireRepository empireRepository;
    private final ZoneRepository zoneRepository;
    private final PasswordEncoder passwordEncoder;
    private final SupplyRepository supplyRepository;

    @Override
    public void run(String... args) throws Exception {
        cargarUsuarios();
        cargarImperios();
        cargarZonas();
        unionZonesAndEmpires();
        System.out.println("Base de datos inicializada con datos por defecto.");
    }

    private void cargarUsuarios() {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@dukes.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRoles(Set.of(RoleName.ROLE_ADMIN, RoleName.ROLE_USER));
            userRepository.save(admin);

            User player1 = new User();
            player1.setUsername("jugador1");
            player1.setEmail("jugador1@dukes.com");
            player1.setPassword(passwordEncoder.encode("12345"));
            player1.setRoles(Set.of(RoleName.ROLE_USER));
            userRepository.save(player1);

            User player2 = new User();
            player2.setUsername("jugador2");
            player2.setEmail("jugador2@dukes.com");
            player2.setPassword(passwordEncoder.encode("12345"));
            player2.setRoles(Set.of(RoleName.ROLE_USER));
            userRepository.save(player2);
        }
    }

    private void cargarImperios() {
        if (empireRepository.count() == 0) {
            String[] imperios = {
                    "British Empire", "French Empire", "German Empire",
                    "Italian Empire", "Austro-Hungarian Empire", "Russian Empire",
                    "Ottoman Empire"
            };

            for (String nombre : imperios) {
                Empire empire = new Empire();
                empire.setName(nombre);
                empireRepository.save(empire);
            }
        }
    }

    private void cargarZonas() {
        if (zoneRepository.count() == 0) {
            List<Zone> zones =
                    new ArrayList<>(List.of(
                            //Free zone
                            createZone("Den", TypeZone.COAST, "Kie, Heligoland Bight, North Sea, Skagerack, Baltic Sea", true, null, null),
                            createZone("Nwy", TypeZone.COAST, "Swe, Norwegian Sea, North Sea, Skagerack, Barents Sea", true, null, null),
                            createZone("Swe", TypeZone.COAST, "Nwy, Fin, Gulf of Bothnia, Baltic Sea, Skagerack", true, null, null),
                            createSplitCoastZone("Bul", "Ser, Rum, Con, Gre, Aegean Sea, Black Sea", true, "NC, SC", null,  "Rum, Black Sea, Con", "Con, Aegean Sea, Gre"),
                            createZone("Gre", TypeZone.COAST, "Alb, Bul, Ionian Sea, Aegean Sea", true, null, null),
                            createZone("Alb", TypeZone.COAST, "Gre, Ser, Tri, Ionian Sea, Adriatic Sea", false, null, null),
                            createZone("Rum", TypeZone.COAST, "Bul, Ser, Bud, Gal, Ukr, Sev, Black Sea", true, null, null),
                            createSplitCoastZone("Spa", "Por, West Mediterranean, Gas, Mar, Mid Atlantic Ocean, Gulf of Lyon", true, "NC, SC", null, "Mid Atlantic Ocean, Gas, Por", "Mid Atlantic Ocean, Por, West Mediterranean, Mar"),
                            createZone("Por", TypeZone.COAST, "Spa, Mid Atlantic Ocean", true, null, null),
                            createZone("Bel", TypeZone.COAST, "Pic, Bur, Ruh, Hol, English Channel, North Sea", true, null, null),
                            createZone("Hol", TypeZone.COAST, "Bel, Ruh, Kie, North Sea, Heligoland Bight", true, null, null),
                            createZone("Tun", TypeZone.COAST, "West Mediterranean, Tyrrhenian Sea, Ionian Sea, Nai", true, null, null),
                            createZone("Nai", TypeZone.COAST, "Tun, West Mediterranean, Mid Atlantic Ocean", false, null, null),
                            //Free zone land
                            createZone("Ser", TypeZone.LAND, "Alb, Tri, Bud, Rum, Bul, Gre", true, null, null),


                            //Sea
                            createZone("English Channel", TypeZone.SEA, "Bre, Lon, Irish Sea, Mid Atlantic Ocean, Pic, Bel, Wal", false, null, null),
                            createZone("Irish Sea", TypeZone.SEA, "English Channel, Mid Atlantic Ocean, North Atlantic Ocean, Wal, LVP", false, null, null),
                            createZone("North Sea", TypeZone.SEA, "Edi, Lon, Yor, Nwy, Hol, Bel, Heligoland Bight, Skagerack, Norwegian Sea", false, null, null),
                            createZone("North Atlantic Ocean", TypeZone.SEA, "Mid Atlantic Ocean, Irish Sea, Norwegian Sea, Cly, LVP", false, null, null),
                            createZone("Heligoland Bight", TypeZone.SEA, "North Sea, Kie, Hol, Den", false, null, null),
                            createZone("Skagerack", TypeZone.SEA, "North Sea, Nwy, Swe, Den, Baltic Sea", false, null, null),
                            createZone("Norwegian Sea", TypeZone.SEA, "North Sea, North Atlantic Ocean, Barents Sea, Nwy, Edi, Cly", false, null, null),
                            createZone("Barents Sea", TypeZone.SEA, "StP, Nwy", false, null, null),
                            createZone("Baltic Sea", TypeZone.SEA,"Gulf of Bothnia, Skagerack, Swe, Den, Pru, Ber, Lvn", false, null, null),
                            createZone("Gulf of Bothnia", TypeZone.SEA, "Baltic Sea, StP, Swe, Fin, Lvn", false, null, null),
                            createZone("Gulf of Lyon", TypeZone.SEA, "West Mediterranean, Tyrrhenian Sea, Spa, Mar, Pie, Tus", false, null, null ),
                            createZone("Tyrrhenian Sea", TypeZone.SEA, "Gulf of Lyon, West Mediterranean, Nap, Rome, Tus, Ionian Sea, Tun", false, null, null),
                            createZone("Ionian Sea", TypeZone.SEA, "Tyrrhenian Sea, Nap, Adriatic Sea, Aegean Sea, Apu, Tun, Gre, Alb", false, null, null),
                            createZone("Adriatic Sea", TypeZone.SEA, "Tri, Ionian Sea, Ven, Apu, Alb", false, null, null),
                            createZone("Aegean Sea", TypeZone.SEA , "Ionian Sea, Eastern Med., Bul, Gre, Con, Smy", false, null, null ),
                            createZone("Eastern Med.", TypeZone.SEA, "Aegean Sea, Smy, Sry", false, null, null),
                            createZone("Black Sea", TypeZone.SEA, "Bul, Sev, Ank, Rum, Arm, Con, Aegean Sea", false, null, null),
                            createZone("Mid Atlantic Ocean", TypeZone.SEA, "Spa, Por, Bre, Gas, North Atlantic Ocean, Irish Sea, English Channel, West Mediterranean, Nai", false, null, null),
                            createZone("West Mediterranean", TypeZone.SEA, "Spa, Mid Atlantic Ocean, Gulf of Lyon, Tyrrhenian Sea, Tun, Nai", false, null, null),

                            //Britsh Empire
                            createZone("Wal", TypeZone.COAST, "Lon, Yor, LVP, Irish Sea, English Channel", false, null, "British Empire"),
                            createZone("LVP", TypeZone.COAST, "Wal, Yor, Cly, Edi, Irish Sea, North Atlantic Ocean", true, null, "British Empire"),
                            createZone("Lon", TypeZone.COAST, "Wal, English Channel, Yor, North Sea", true, null, "British Empire"),
                            createZone("Yor", TypeZone.COAST, "Lon, Wal, LVP, Edi, North Sea", false, null, "British Empire"),
                            createZone("Cly", TypeZone.COAST, "Edi, LVP, North Atlantic Ocean, Norwegian Sea", false, null, "British Empire"),
                            createZone("Edi", TypeZone.COAST, "LVP, Cly, Yor, North Sea, Norwegian Sea", true, null, "British Empire"),

                            //Empire French
                            createZone("Gas", TypeZone.COAST, "Spa, Mar, Bur, Bre, Par, Mid Atlantic Ocean", false, null, "French Empire"),
                            createZone("Mar", TypeZone.COAST, "Gas, Bur, Pie, Gulf of Lyon, Spa", true, null, "French Empire"),
                            createZone("Bur", TypeZone.LAND, "Mar, Gas, Par, Mun, Ruh, Pic, Bel", false, null, "French Empire"),
                            createZone("Par", TypeZone.LAND, "Bur, Gas, Bre, Pic", true, null, "French Empire"),
                            createZone("Bre", TypeZone.COAST, "Pic, Par, Gas, English Channel, Mid Atlantic Ocean", true, null, "French Empire"),
                            createZone("Pic", TypeZone.COAST, "Bel, Par, Bur, Bre, English Channel", false, null, "French Empire"),

                            //Russian empire
                            createZone("Fin", TypeZone.COAST, "Swe, StP, Gulf of Bothnia", false, null, "Russian Empire"),
                            createSplitCoastZone("StP", "Fin, Mos, Lvn, Barents Sea, Gulf of Bothnia", true, "NC, SC", "Russian Empire", "Barents Sea, Nwy", "Gulf of Bothnia, Fin, Lvn"),
                            createZone("Lvn", TypeZone.COAST, "War, Pru, StP, Mos, Baltic Sea, Gulf of Bothnia", false, null, "Russian Empire"),
                            createZone("Mos", TypeZone.LAND, "StP, Lvn, War, Ukr, Sev", true, null, "Russian Empire"),
                            createZone("War", TypeZone.LAND, "Lvn, Ukr, Mos, Pru, Sil, Gal",true, null, "Russian Empire" ),
                            createZone("Ukr", TypeZone.LAND, "War, Gal, Sev, Rum, Mos", false, null, "Russian Empire"),
                            createZone("Sev", TypeZone.COAST, "Ukr, Mos, Arm, Rum, Black Sea", true, null, "Russian Empire"),

                            //Ottoman Empire
                            createZone("Con", TypeZone.COAST, "Bul, Ank, Smy, Black Sea, Aegean Sea", true, null, "Ottoman Empire"),
                            createZone("Ank", TypeZone.COAST, "Con, Smy, Arm, Black Sea", true, null, "Ottoman Empire"),
                            createZone("Arm", TypeZone.COAST, "Sev, Sry, Ank, Smy, Black Sea", false, null, "Ottoman Empire"),
                            createZone("Sry", TypeZone.COAST, "Arm, Smy, Eastern Med.", false, null, "Ottoman Empire"),
                            createZone("Smy", TypeZone.COAST, "Con, Ank, Arm, Sry, Aegean Sea, Eastern Med.", true, null, "Ottoman Empire"),

                            //Italian Empire
                            createZone("Pie", TypeZone.COAST, "Mar, Try, Ven, Tus, Gulf of Lyon", false, null, "Italian Empire"),
                            createZone("Tus", TypeZone.COAST, "Ven, Pie, Rome, Tyrrhenian Sea, Gulf of Lyon", false, null, "Italian Empire"),
                            createZone("Rome", TypeZone.COAST, "Tus, Ven, Apu, Nap, Tyrrhenian Sea", true, null, "Italian Empire"),
                            createZone("Nap", TypeZone.COAST, "Apu, Rome, Ionian Sea, Tyrrhenian Sea", true, null, "Italian Empire"),
                            createZone("Apu", TypeZone.COAST, "Nap, Ven, Rome, Adriatic Sea, Ionian Sea", false, null, "Italian Empire"),
                            createZone("Ven", TypeZone.COAST, "Rome, Tus, Pie, Tyr, Tri, Adriatic Sea", true, null, "Italian Empire" ),

                            //German Empire
                            createZone("Kie", TypeZone.COAST, "Hol, Ruh, Mun, Ber, Den, Heligoland Bight, Baltic Sea", true, null,"German Empire"),
                            createZone("Ruh", TypeZone.LAND, "Mun, Bel, Hol, Kie, Bur", false, null, "German Empire"),
                            createZone("Mun", TypeZone.LAND, "Bur, Tyr, Boh, Sil, Ber, Kie, Ruh", true, null,"German Empire"),
                            createZone("Sil", TypeZone.LAND, "Boh, Gal, War, Pru, Ber, Mun", false, null,"German Empire" ),
                            createZone("Pru", TypeZone.COAST, "Sil, War, Ber, Lvn, Baltic Sea", false, null, "German Empire" ),
                            createZone("Ber", TypeZone.COAST, "Sil, Pru, Mun, Kie, Baltic Sea", true, null, "German Empire" ),

                            //Austro-Hungarian Empire
                            createZone("Boh", TypeZone.LAND, "Sil, Mun, Tyr, Vie, Gal", false, null, "Austro-Hungarian Empire"),
                            createZone("Tyr", TypeZone.LAND, "Boh, Tri, Vie, Ven, Mun, Pie", false, null,  "Austro-Hungarian Empire"),
                            createZone("Tri", TypeZone.COAST, "Tyr, Ven, Vie, Bud, Ser, Alb, Adriatic Sea", true, null,  "Austro-Hungarian Empire"),
                            createZone("Vie", TypeZone.LAND, "Tyr, Tri, Bud, Gal, Boh", true, null,  "Austro-Hungarian Empire"),
                            createZone("Bud", TypeZone.LAND, "Tri, Ser, Vie, Rum, Gal", true, null,  "Austro-Hungarian Empire"),
                            createZone("Gal", TypeZone.LAND, "Bud, Vie, Rum, Boh, Sil, War, Ukr", false, null,  "Austro-Hungarian Empire")
                    ));
            zoneRepository.saveAll(zones);
        }
    }

    private Zone createZone(String name, TypeZone type, String adjacent, boolean supply, String avaiblePorts, String empire) {
        Zone zone = new Zone();
        zone.setName(name);
        zone.setType(type);
        if (supply) {
            Supply supplyZone = new Supply();
            supplyZone.setName(name);
            if(empire != null) {
                supplyZone.setSupplyCapitalize(true);
            }
            supplyRepository.save(supplyZone);
            zone.setSupply(supplyZone);
        }
        zone.setZonesAdjacent(adjacent);
        if (avaiblePorts != null) {
            zone.setAvailablePorts(avaiblePorts);
        }
        if (empire != null) {
            zone.setEmpire(empireRepository.findByName(empire).orElse(null));
        }
        //Forzamos nulo
        zone.setPortNC(null);
        zone.setPortSC(null);
        return zone;
    }

    private Zone createSplitCoastZone(String name, String adjacent, boolean supply, String ports, String empire, String adjNC, String adjSC) {
        Zone zone = createZone(name, TypeZone.COAST, adjacent, supply, ports, empire);
        zone.setAdjacentNC(adjNC);
        zone.setAdjacentSC(adjSC);

        // Iniciamos ambos en false, el resto de la tabla quedara nulo
        zone.setPortNC(false);
        zone.setPortSC(false);

        return zone;
    }

    private void unionZonesAndEmpires() {
        List<Empire> empires = empireRepository.findAll();
        List<Zone> zones = zoneRepository.findAll();
        for (Empire empire : empires) {
            List<Zone> zonesEmpire = new ArrayList<>();

            for (Zone zone : zones) {
                if (empire.equals(zone.getEmpire())) {
                    zonesEmpire.add(zone);
                }
            }
            empire.setZones(zonesEmpire);
            empireRepository.save(empire);
        }
    }
}