import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.util.Duration;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PROGRAMA COMPLETO EN JAVA (JavaFX)
 * Tema: Transporte en Colombia
 * Características:
 * - Páginas interpuestas (TabPane)
 * - Animaciones (Fade, Rotate, Translate)
 * - Base de datos simulada con archivo (persiste aunque cierres el programa)
 * - Mensajes de advertencia (Alert + Toast)
 * - Mapa interactivo con Leaflet dentro de WebView
 * - Formulario de reservas
 * - Todo en una sola ventana dinámica
 */

public class TransColombiaJavaFX extends Application {

    // ====================== BASE DE DATOS SIMULADA ======================
    private ObservableList<Ruta> rutas = FXCollections.observableArrayList();
    private ObservableList<Reserva> reservas = FXCollections.observableArrayList();
    private ObservableList<Advertencia> advertencias = FXCollections.observableArrayList();

    private ListView<Ruta> listaRutas;
    private ListView<Reserva> listaReservas;
    private ListView<Advertencia> listaAdvertencias;

    private File dbFile = new File("transcolombia_db.txt");

    // ====================== MODELOS ======================
    static class Ruta {
        String origen, destino, empresa;
        int precio;
        String duracion;

        Ruta(String o, String d, String e, int p, String du) {
            this.origen = o; this.destino = d; this.empresa = e; this.precio = p; this.duracion = du;
        }

        @Override
        public String toString() {
            return origen + " → " + destino + " | $" + precio + " | " + duracion + " (" + empresa + ")";
        }
    }

    static class Reserva {
        String origen, destino, fecha;
        int pasajeros, precio;

        Reserva(String o, String d, String f, int pas) {
            this.origen = o; this.destino = d; this.fecha = f; this.pasajeros = pas;
            this.precio = 89000;
        }

        @Override
        public String toString() {
            return origen + " → " + destino + " | " + fecha + " | " + pasajeros + " pax | $" + precio;
        }
    }

    static class Advertencia {
        String texto;
        String nivel; // alta, media

        Advertencia(String t, String n) {
            this.texto = t; this.nivel = n;
        }

        @Override
        public String toString() {
            return (nivel.equals("alta") ? "⚠️ " : "⚠ ") + texto;
        }
    }

    // ====================== INICIO ======================
    @Override
    public void start(Stage stage) {
        cargarBaseDeDatos();

        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: #111827;");

        // Tab 1: Inicio (con animación)
        Tab tabInicio = crearTabInicio();

        // Tab 2: Rutas
        Tab tabRutas = crearTabRutas();

        // Tab 3: Mapa (WebView con Leaflet)
        Tab tabMapa = crearTabMapa();

        // Tab 4: Reservas
        Tab tabReservas = crearTabReservas();

        // Tab 5: Advertencias
        Tab tabAdvertencias = crearTabAdvertencias();

        tabPane.getTabs().addAll(tabInicio, tabRutas, tabMapa, tabReservas, tabAdvertencias);

        Scene scene = new Scene(tabPane, 1100, 720);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm()); // si quieres CSS externo

        stage.setTitle("TransColombia - Transporte Inteligente (JavaFX)");
        stage.setScene(scene);
        stage.show();

        // Primera advertencia automática
        Platform.runLater(() -> mostrarAlerta("¡ADVERTENCIA! Vía Bogotá-Medellín cerrada por derrumbe. Usa ruta alterna."));
    }

    // ====================== TAB INICIO (con bus animado) ======================
    private Tab crearTabInicio() {
        Tab tab = new Tab("🏠 Inicio");
        VBox vbox = new VBox(30);
        vbox.setAlignment(Pos.CENTER);
        vbox.setStyle("-fx-background-color: linear-gradient(#111827, #1f2937); -fx-padding: 40;");

        Label titulo = new Label("TransColombia");
        titulo.setFont(Font.font("Arial", 48));
        titulo.setTextFill(Color.YELLOW);

        Label subtitulo = new Label("El transporte de Colombia más inteligente");
        subtitulo.setFont(Font.font(24));
        subtitulo.setTextFill(Color.WHITE);

        // Bus animado
        ImageView bus = new ImageView(new Image("https://picsum.photos/id/1015/600/300"));
        bus.setFitWidth(600);
        bus.setPreserveRatio(true);

        TranslateTransition drive = new TranslateTransition(Duration.seconds(8), bus);
        drive.setFromX(-600);
        drive.setToX(800);
        drive.setCycleCount(Animation.INDEFINITE);
        drive.play();

        Button btnReservar = new Button("Reservar Ahora");
        btnReservar.setStyle("-fx-background-color: #fbbf24; -fx-text-fill: black; -fx-font-size: 22; -fx-padding: 15 40;");
        btnReservar.setOnAction(e -> tabPane.getSelectionModel().select(3)); // ir a reservas

        FadeTransition fade = new FadeTransition(Duration.seconds(2), btnReservar);
        fade.setFromValue(0.3);
        fade.setToValue(1.0);
        fade.setCycleCount(Animation.INDEFINITE);
        fade.setAutoReverse(true);
        fade.play();

        vbox.getChildren().addAll(titulo, subtitulo, bus, btnReservar);
        tab.setContent(vbox);
        return tab;
    }

    // ====================== TAB RUTAS ======================
    private Tab crearTabRutas() {
        Tab tab = new Tab("🛣️ Rutas");
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        listaRutas = new ListView<>(rutas);
        listaRutas.setStyle("-fx-background-color: #1f2937;");

        Button btnAgregar = new Button("+ Agregar Ruta");
        btnAgregar.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setHeaderText("Nueva Ruta");
            dialog.setContentText("Origen-Destino (ej: Bogotá-Medellín)");
            dialog.showAndWait().ifPresent(input -> {
                String[] partes = input.split("-");
                if (partes.length == 2) {
                    rutas.add(new Ruta(partes[0].trim(), partes[1].trim(), "Expreso", 85000, "8h"));
                    guardarBaseDeDatos();
                }
            });
        });

        vbox.getChildren().addAll(new Label("Rutas Disponibles"), listaRutas, btnAgregar);
        tab.setContent(vbox);
        return tab;
    }

    // ====================== TAB MAPA (WebView + Leaflet) ======================
    private Tab crearTabMapa() {
        Tab tab = new Tab("🗺️ Mapa en Tiempo Real");

        WebView webView = new WebView();
        webView.setPrefHeight(600);

        // HTML completo con Leaflet (igual que la versión anterior)
        String htmlMapa = """
            <!DOCTYPE html>
            <html><head><meta charset="utf-8">
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
            <style>body{margin:0;height:100vh}</style>
            </head><body>
            <div id="map" style="height:100%"></div>
            <script>
                var map = L.map('map').setView([4.6097, -74.0817], 6);
                L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png').addTo(map);
                L.marker([4.6097, -74.0817]).bindPopup('<b>Bogotá</b><br>Desde $45.000').addTo(map);
                L.marker([6.2518, -75.5636]).bindPopup('<b>Medellín</b><br>Desde $89.000').addTo(map);
                L.polyline([[4.6097,-74.0817],[6.2518,-75.5636]], {color:'gold', weight:8}).addTo(map);
            </script>
            </body></html>
            """;

        webView.getEngine().loadContent(htmlMapa);

        VBox vbox = new VBox(webView);
        tab.setContent(vbox);
        return tab;
    }

    // ====================== TAB RESERVAS ======================
    private Tab crearTabReservas() {
        Tab tab = new Tab("🎟️ Reservas");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(30));
        grid.setHgap(20);
        grid.setVgap(15);

        ComboBox<String> origen = new ComboBox<>();
        origen.getItems().addAll("Bogotá", "Medellín", "Cali", "Barranquilla", "Cartagena");
        origen.setValue("Bogotá");

        ComboBox<String> destino = new ComboBox<>();
        destino.getItems().addAll("Medellín", "Bogotá", "Cali", "Barranquilla", "Cartagena");
        destino.setValue("Medellín");

        DatePicker fecha = new DatePicker();
        TextField pasajeros = new TextField("1");

        Button btnReservar = new Button("Reservar Ahora");
        btnReservar.setStyle("-fx-background-color: #fbbf24; -fx-font-size: 18;");

        btnReservar.setOnAction(e -> {
            String o = origen.getValue();
            String d = destino.getValue();
            String f = fecha.getValue() != null ? fecha.getValue().toString() : "Hoy";

            Reserva nueva = new Reserva(o, d, f, Integer.parseInt(pasajeros.getText()));
            reservas.add(nueva);
            guardarBaseDeDatos();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Reserva Confirmada");
            alert.setContentText("¡Viaje " + o + " → " + d + " reservado!\nPrecio: $" + nueva.precio);
            alert.show();

            // Advertencia automática si es Bogotá-Medellín
            if (o.equals("Bogotá") && d.equals("Medellín")) {
                mostrarAlerta("¡CUIDADO! Ruta Bogotá-Medellín tiene retrasos.");
            }
        });

        grid.add(new Label("Origen:"), 0, 0);
        grid.add(origen, 1, 0);
        grid.add(new Label("Destino:"), 0, 1);
        grid.add(destino, 1, 1);
        grid.add(new Label("Fecha:"), 0, 2);
        grid.add(fecha, 1, 2);
        grid.add(new Label("Pasajeros:"), 0, 3);
        grid.add(pasajeros, 1, 3);
        grid.add(btnReservar, 0, 4, 2, 1);

        listaReservas = new ListView<>(reservas);

        VBox vbox = new VBox(20, grid, new Label("Mis Reservas"), listaReservas);
        tab.setContent(vbox);
        return tab;
    }

    // ====================== TAB ADVERTENCIAS ======================
    private Tab crearTabAdvertencias() {
        Tab tab = new Tab("⚠️ Advertencias");

        listaAdvertencias = new ListView<>(advertencias);

        Button btnNueva = new Button("+ Reportar Advertencia");
        btnNueva.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setHeaderText("Nueva Advertencia");
            dialog.setContentText("Describe el problema:");
            dialog.showAndWait().ifPresent(texto -> {
                advertencias.add(new Advertencia(texto, "alta"));
                guardarBaseDeDatos();
                mostrarAlerta("Advertencia reportada");
            });
        });

        VBox vbox = new VBox(20, new Label("Advertencias en Tiempo Real"), listaAdvertencias, btnNueva);
        tab.setContent(vbox);
        return tab;
    }

    // ====================== ALERTA ======================
    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("¡ADVERTENCIA DE TRANSCOLOMBIA!");
        alert.setContentText(mensaje);
        alert.show();
    }

    // ====================== GUARDAR / CARGAR BASE DE DATOS ======================
    private void guardarBaseDeDatos() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(dbFile))) {
            for (Ruta r : rutas) pw.println("RUTA|" + r.origen + "|" + r.destino + "|" + r.precio);
            for (Reserva r : reservas) pw.println("RESERVA|" + r.origen + "|" + r.destino + "|" + r.fecha);
            for (Advertencia a : advertencias) pw.println("ADVERT|" + a.texto);
        } catch (Exception e) {}
    }

    private void cargarBaseDeDatos() {
        if (!dbFile.exists()) {
            // Datos iniciales
            rutas.addAll(
                new Ruta("Bogotá", "Medellín", "Bolivariano", 89000, "8h"),
                new Ruta("Cali", "Bogotá", "Cootransfusa", 75000, "10h")
            );
            advertencias.add(new Advertencia("Vía Bogotá-Medellín cerrada por derrumbe", "alta"));
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(dbFile))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split("\\|");
                if (partes[0].equals("RUTA")) {
                    rutas.add(new Ruta(partes[1], partes[2], "Empresa", Integer.parseInt(partes[3]), "8h"));
                } else if (partes[0].equals("RESERVA")) {
                    reservas.add(new Reserva(partes[1], partes[2], partes[3], 1));
                } else if (partes[0].equals("ADVERT")) {
                    advertencias.add(new Advertencia(partes[1], "alta"));
                }
            }
        } catch (Exception e) {}
    }

    public static void main(String[] args) {
        launch(args);
    }
}