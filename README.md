# System Power Controller

Aplicación en Java que permite apagar, reiniciar o suspender el equipo
detectando el sistema operativo y ejecutando el comando adecuado mediante `ProcessBuilder`.

## Funcionalidades

- Detecta si el SO es Windows o Linux.
- Permite elegir entre:
    - Apagar
    - Reiniciar
    - Suspender
- Pide un tiempo de espera.
- Construye el comando correspondiente.
- Solicita confirmación del usuario.
- Ejecuta el proceso.
- Muestra el código de salida.

## Ejecución

Compilar:

```bash
javac src/PowerController.java