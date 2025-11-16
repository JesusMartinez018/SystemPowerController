import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Esta clase permite elegir entre apagar, reiniciar o suspender el equipo.
 * Detecta automáticamente el sistema operativo, construye el comando adecuado
 * para Windows o Linux, pide confirmación al usuario y finalmente
 * ejecuta el proceso con ProcessBuilder.
 */

public class PowerController {
    public static void main(String[] args) throws IOException {

        Scanner sc = new Scanner(System.in);
        int opcion;
        int tiempoEspera = 0;

        //Detectar el SO
        String so = System.getProperty("os.name").toLowerCase(); // Nombre del SO en minúsculas
        boolean esWindows = so.contains("win");
        String tipoSO = esWindows ? "Windows" : "Linux";

        System.out.println("Tiene un ordenador con el SO: " +tipoSO);

        // --- Menú principal ---
        System.out.println("Elige una acción:");
        System.out.println("1. Apagar");
        System.out.println("2. Reiniciar");
        System.out.println("3. Suspender");

        opcion = sc.nextInt(); // Lee el número que escribe el usuario

        String accion ="";
        switch (opcion) {
            case 1:
                accion ="apagar";
                System.out.println("Has elegido APAGAR.");
                break;
            case 2:
                accion ="reiniciar";
                System.out.println("Has elegido REINICIAR.");
                break;
            case 3:
                accion ="suspender";
                System.out.println("Has elegido SUSPENDER.");
                break;
            default:
                System.out.println("Opción incorrecta. Debes elegir 1, 2 o 3.");
                return; // Sale del programa si no elige bien
        }

        // Repetimos hasta que el valor sea correcto
        do {
            System.out.println("¿Cuántos segundos quieres que pasen antes de ejecutar el proceso?");
            System.out.print("(Introduce un número mayor que 0): ");
            tiempoEspera = sc.nextInt();

            if (tiempoEspera <= 0) {
                System.out.println("El tiempo debe ser mayor que 0. Inténtalo otra vez.\n");
            }

        } while (tiempoEspera <= 0); // Se repite mientras no sea válido

        //Construir la lista de comandos segun el SO y la accion
        List<String> listaComando;
        if (esWindows){
            switch (accion){
                case "apagar":
                    listaComando = Arrays.asList("cmd", "/c" , "shutdown" , "/s" , "/t" ,  String.valueOf(tiempoEspera)) ;
                    break;
                case "reiniciar":
                    listaComando = Arrays.asList("cmd", "/c", "shutdown", "/r", "/t", String.valueOf(tiempoEspera) ) ;
                    break;
                case "suspender":
                    listaComando = Arrays.asList("cmd",  "/c",
                            "timeout /t " + tiempoEspera + " & rundll32.exe powrprof.dll,SetSuspendState 0,1,0") ;
                    break;
                default:
                    throw new IllegalStateException("Acción no valida");
            }
        } else { //es Linux
            switch (accion){
                case "apagar":
                    listaComando= Arrays.asList("bash", "-lc" ,"sleep " + tiempoEspera + "; systemctl poweroff");
                    break;
                case "reiniciar":
                    listaComando = Arrays.asList("bash", "-lc" ,"sleep " + tiempoEspera + "; systemctl reboot") ;
                    break;
                case "suspender":
                    listaComando = Arrays.asList("bash", "-lc", "sleep " +tiempoEspera +"; systemctl suspend") ;
                    break;
                default: throw new IllegalStateException("Acción no valida");
            }
        }
        //Crear el ProcessBuilder
        ProcessBuilder pb = new ProcessBuilder(listaComando);

        // Le digo al ProcessBuilder que ejecute el comando desde la carpeta donde estoy ahora
        // El punto (".") significa "el directorio actual"
        pb.directory(new java.io.File("."));

        System.out.println("\nProcessBuilder creado correctamente");

        // Muestro por pantalla la ruta completa de la carpeta donde se va a ejecutar el proceso.
        System.out.println("Directorio de trabajo: " +pb.directory().getAbsolutePath());

        //Mostrar el comando real (lista del ProcessBuilder)
        System.out.println("\nComando (lista técnica del ProcessBuilder)");
        System.out.println(pb.command());

        //CONFIRMACIÓN DEL USUARIO
        System.out.println("\nSeguro que quiere ejecutar este comando (s/n): ");
        sc.nextLine();
        String confirmacion = sc.nextLine().trim().toLowerCase();

        //Si el usuario dice "n" o algo distinto de "s" no ejecutamos nada
        if (!confirmacion.equals("s")){
            System.out.println("Operación  cancelada por el usuario. No se ejecutará ningún comando");
            return; //sale del programa
        }
        //No ha salido del programa, se ejecuta
        System.out.println("Ejecutando comando...");

        //EJECUTAR EL COMANDO

        Process proceso = null;
        try {
            //Inicia el proceso real
            proceso = pb.start();

            //Intento mostrar el PID si el JDK lo soporta
            try {
                long pid = proceso.pid();
                System.out.println("PID del proceso lanzado: " +pid);
            }catch (UnsupportedOperationException e){
                System.out.println("PID no soportado por esta versión de Java");
            }

            //ESPERAR A QUE TERMINE
            System.out.println("Esperando a que el proceso termine...");

            int exitCode = proceso.waitFor(); //Espera a que el proceso termine

            System.out.println("Proceso finalizado con codigo: " +exitCode);

            if (exitCode !=0){
                System.out.println("El comando no terminó correctamente");
                System.out.println("Puede requerir algún tipo de permisos (sudo/admin...)");
            }else {
                System.out.println("El comando terminó con éxito");
            }
        }catch (Exception e){
            System.out.println("Error al ejecutar el comando: ");
            e.printStackTrace();
        }


    }
}
