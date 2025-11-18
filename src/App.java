import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class App {

    // ===================== MODELO DEL REGISTRO ===========================
    static class RegistroTemp {
        String ciudad;
        LocalDate fecha;
        double temperatura;

        RegistroTemp(String ciudad, String fecha, double temperatura) {
            this.ciudad = ciudad;
            this.fecha = LocalDate.parse(
                    fecha,
                    DateTimeFormatter.ofPattern("dd/MM/yyyy")
            );
            this.temperatura = temperatura;
        }

        public String getCiudad() { return ciudad; }
        public LocalDate getFecha() { return fecha; }
        public double getTemperatura() { return temperatura; }
    }

    // ===================== CARGAR CSV DESDE SRC ===========================
    public static List<RegistroTemp> cargarCSV() {
        try {
            InputStream is = App.class.getResourceAsStream("/temperaturas.csv");

            if (is == null) {
                System.out.println(" No se encontró el archivo temperaturas.csv dentro de src.");
                return Collections.emptyList();
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(is));

            return reader.lines()
                    .skip(1)
                    .map(l -> l.split(","))
                    .map(a -> new RegistroTemp(
                            a[0].trim(),
                            a[1].trim(),
                            Double.parseDouble(a[2].trim())
                    ))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            System.out.println(" Error cargando CSV: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // ========================= MAIN ======================================
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        List<RegistroTemp> datos = cargarCSV();
        if (datos.isEmpty()) {
            System.out.println("No se puede continuar. No hay datos cargados del CSV.");
            return;
        }

        // ---------------------- RANGO DE FECHAS -------------------------
        System.out.println("\nFecha inicial (dd/MM/yyyy): ");
        LocalDate f1 = LocalDate.parse(sc.nextLine(), fmt);

        System.out.println("Fecha final (dd/MM/yyyy): ");
        LocalDate f2 = LocalDate.parse(sc.nextLine(), fmt);

        Map<String, Double> promedios = datos.stream()
                .filter(r -> !r.getFecha().isBefore(f1) && !r.getFecha().isAfter(f2))
                .collect(Collectors.groupingBy(
                        RegistroTemp::getCiudad,
                        Collectors.averagingDouble(RegistroTemp::getTemperatura)
                ));

        System.out.println("\n PROMEDIO POR CIUDAD:");
        promedios.forEach((c, p) -> System.out.println(c + ": " + p));

        // ---------------------- CIUDAD MÁS CALIENTE Y MÁS FRÍA -------------------------
        System.out.println("\nFecha para comparar temperatura (dd/MM/yyyy): ");
        LocalDate fecha = LocalDate.parse(sc.nextLine(), fmt);

        List<RegistroTemp> dia = datos.stream()
                .filter(r -> r.getFecha().equals(fecha))
                .collect(Collectors.toList());

        if (dia.isEmpty()) {
            System.out.println(" No hay datos para esa fecha.");
            return;
        }

        RegistroTemp max = dia.stream()
                .max(Comparator.comparingDouble(RegistroTemp::getTemperatura))
                .orElse(null);

        RegistroTemp min = dia.stream()
                .min(Comparator.comparingDouble(RegistroTemp::getTemperatura))
                .orElse(null);

        System.out.println("\n Ciudad más calurosa:");
        System.out.println(max.ciudad + " → " + max.temperatura);

        System.out.println("\n Ciudad menos calurosa:");
        System.out.println(min.ciudad + " → " + min.temperatura);
    }
}
