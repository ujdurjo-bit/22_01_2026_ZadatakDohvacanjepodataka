/*Napiši Java konzolnu aplikaciju sa sljedećim funkcionalnostima:
Korisniku se prikazuje izbornik sa sljedećim opcijama:
 1 – nova država
2 - izmjena postojeće države
3 - brisanje postojeće države
4 – prikaz svih država sortiranih po nazivu
5 – kraj

Opcije 1 do 4 odnose se na CRUD operacije and tablicom Drzava u bazi AdventureWorks
Odabirom opcije 2 i 3, od korisnika je potrebno tražiti ID države koje želite izmijeniti ili pobrisati
Napomena: brišite i mijenjajte samo one države koje ste Vi ubacili (one za koje je IdDrzava veći od 3)*/

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        DataSource dataSource = createDatasource();


        while (true) {
            prikaziIzbornik();
            int izbor = sc.nextInt();
            sc.nextLine();

            switch (izbor) {
                case 1:
                    dodajDrzavu(dataSource);
                    break;
                case 2:
                    izmijeniDrzavu(dataSource);
                    break;
                case 3:
                    obrisiDrzavu(dataSource);
                    break;
                case 4:
                    prikaziDrzave(dataSource);
                    break;
                case 5:
                    System.out.println("Završili ste rad u programu.");
                    sc.close();
                    return;
                default:
                    System.out.println("Neispravan izbor!");
            }
        }
    }


    //metoda spajanje na bazu
    private static DataSource createDatasource() {

        SQLServerDataSource ds = new SQLServerDataSource();
        ds.setServerName("localhost");
        ds.setDatabaseName("AdventureWorksOBP");
        ds.setUser("sa");
        ds.setPassword("SQL");
        ds.setEncrypt(false);
        return ds;

    }

    private static void prikaziIzbornik() {
        System.out.println("\nDobrodošli u glavni izbornik");
        System.out.println("1. Nova država");
        System.out.println("2. Izmjena postojeće države");
        System.out.println("3. Brisanje postojeće države");
        System.out.println("4. Prikaz svih država ");
        System.out.println("5. Kraj");
        System.out.print("\nMolimo odaberite željenu opciju: \n");
    }

    private static void dodajDrzavu(DataSource ds) {
        System.out.print("Unesite naziv države: ");
        String naziv = sc.nextLine();

        try (Connection connection = ds.getConnection();
             Statement stmt = connection.createStatement()) {

            String sql = "INSERT INTO Drzava (Naziv) VALUES ('" + naziv + "')";
            int rowsInserted = stmt.executeUpdate(sql);

            if (rowsInserted > 0) {

                System.out.println("Država '" + naziv + "' uspješno dodana!");
            }

        } catch (SQLException e) {
            System.err.println("Greška pri dodavanju države!");
            e.printStackTrace();
        }
    }

    private static void izmijeniDrzavu (DataSource ds) {
        System.out.print("Unesite ID države koju želite izmijeniti: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (id <=3) {
            System.err.println("Nažalost, možete mijenjati samo države čiji je ID > 3.");
            return;
        }

        System.out.println("Unesite novi naziv države");
        String noviNaziv = sc.nextLine();


        try (Connection connection = ds.getConnection();
             Statement stmt = connection.createStatement()) {

            String sql = "UPDATE Drzava SET Naziv = '" + noviNaziv + "' WHERE idDrzava = " + id;
            int rowsAffected = stmt.executeUpdate(sql);

            if (rowsAffected > 0) {
                System.out.println("Država '" + noviNaziv + "' uspješno izmijenjena!");
            } else {
                System.out.println("Država s ID " + id + " nije pronađena!");
            }
        } catch (SQLException e) {
            System.err.println("Greška pri izmjeni države!");
            e.printStackTrace();
        }
    }

    private static void obrisiDrzavu (DataSource ds) {
        System.out.print("Unesite ID države koju želite obrisati: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (id <=3) {
            System.out.println("Nažalost, možete brisati samo države čiji je ID > 3.");
            return;
        }
        System.out.println("Brisanje države je nepovratno. Jeste li sigurni? (da/ne)");
        String brisanje = sc.nextLine();

        if(brisanje.equalsIgnoreCase("ne")) {
            System.out.println("Brisanje otkazano.");
            return;
        }

        if (!brisanje.equalsIgnoreCase("da")) {
            System.out.println("Niste odgovorili s 'da' ili 'ne'. Brisanje otkazano.");
            return;
        }


        try (Connection connection = ds.getConnection();
             Statement stmt = connection.createStatement()) {

            String sql = "DELETE FROM Drzava WHERE idDrzava = " +id;
            int rowsdeleted = stmt.executeUpdate(sql);

            if (rowsdeleted > 0) {
                System.out.println("Država uspješno obrisana!");
            } else {
                System.out.println("Država s ID " + id + " nije pronađena!");
            }
        } catch (SQLException e) {
            System.err.println("Greška pri brisanju države!");
            e.printStackTrace();
        }

    }

    private static void prikaziDrzave(DataSource ds) {

        try (Connection connection = ds.getConnection();
             Statement stmt = connection.createStatement()) {

            String sql = "SELECT idDrzava, Naziv FROM Drzava ORDER BY Naziv";
            ResultSet resultSet = stmt.executeQuery(sql);

            while (resultSet.next()) {
                System.out.printf("%d %s \n", resultSet.getInt("idDrzava"), resultSet.getString("Naziv"));
            }
            resultSet.close();

        } catch (SQLException e) {
            System.err.println("Greška pri prikazu država!");
            e.printStackTrace();
        }
    }

}