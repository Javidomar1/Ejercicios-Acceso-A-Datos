package com.mycompany.serializacion;

import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class Main {

    private static final Path RUTA_DATA = Path.of("datos/consolas.data");
    private static final Path RUTA_JSON = Path.of("datos/consolas.json");
    private static final Path RUTA_XML = Path.of("datos/consolas.xml");

    public static void main(String[] args) throws IOException {
        Path[] rutas = {
            RUTA_DATA,
            RUTA_JSON,
            RUTA_XML,
        };

        for (Path ruta : rutas) {
            if (Files.exists(ruta)) {
                System.out.println("El fichero ya existe: " + ruta);
            } else {
                if (ruta.getParent() != null) {
                    Files.createDirectories(ruta.getParent());
                }
                Files.createFile(ruta);
                System.out.println("Fichero creado correctamente: " + ruta);
            }
        }
        Scanner sc = new Scanner(System.in);
        int opcion = -1;

        do {
            System.out.println("\n=== GESTIÓN DE CONSOLAS ===");
            System.out.println("1. Crear consola");
            System.out.println("2. Leer consolas");
            System.out.println("3. Actualizar consola");
            System.out.println("4. Borrar consola");
            System.out.println("5. Exportar a JSON");
            System.out.println("6. Exportar a XML (DOM)");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");

            try {
                opcion = sc.nextInt();
                sc.nextLine(); // Limpiamos el buffer

                switch (opcion) {
                    case 1:
                        System.out.print("Nombre de la consola: ");
                        String nombre = sc.nextLine();

                        System.out.print("Capacidad (GB): ");
                        int capacidad = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Clave parental (transient): ");
                        String clave = sc.nextLine();

                        System.out.print("Modelo de mando: ");
                        String modeloMando = sc.nextLine();

                        System.out.print("¿Mando inalámbrico? (true/false): ");
                        boolean inalambrico = sc.nextBoolean();
                        sc.nextLine();

                        ArrayList<Juego> juegos = new ArrayList<>();
                        System.out.print("¿Cuántos juegos quieres añadir?: ");
                        int numJuegos = sc.nextInt();
                        sc.nextLine();

                        for (int i = 0; i < numJuegos; i++) {
                            System.out.print("Título del juego " + (i + 1) + ": ");
                            String titulo = sc.nextLine();
                            System.out.print("Género del juego " + (i + 1) + ": ");
                            String genero = sc.nextLine();
                            juegos.add(new Juego(titulo, genero));
                        }

                        Consola nueva = new Consola(clave, nombre, capacidad, new Mando(modeloMando, inalambrico), juegos);
                        crear(nueva);
                        System.out.println("Consola guardada correctamente.");
                        break;

                    case 2:
                        System.out.println("=== LISTADO DE CONSOLAS ===");
                        leer();
                        break;

                    case 3:
                        System.out.print("Nombre de la consola a actualizar: ");
                        String nombreActualizar = sc.nextLine();
                        actualizar(nombreActualizar);
                        break;

                    case 4:
                        System.out.print("Nombre de la consola a borrar: ");
                        String nombreBorrar = sc.nextLine();
                        borrar(nombreBorrar);
                        System.out.println("Operación de borrado finalizada.");
                        break;

                    case 5:
                        System.out.println("=== EXPORTAR A JSON ===");
                        exportarJson();
                        System.out.println(Files.readString(RUTA_JSON));
                        break;
                    case 6:
                        System.out.println("=== EXPORTAR A XML (DOM) ===");
                        try {
                            expotarXML();
                            if (Files.exists(RUTA_XML)) {
                                System.out.println(Files.readString(RUTA_XML));
                            }
                        } catch (Exception e) {
                            System.out.println("Error al exportar el XML: " + e.getMessage());
                        }
                        break;
                    case 0:
                        System.out.println("Saliendo del programa...");
                        break;

                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                sc.nextLine(); // Limpiamos Buffer
            }
        } while (opcion != 0);
    }

    public static void crear(Consola c) throws IOException, ClassNotFoundException {
        ArrayList<Consola> lista = new ArrayList<>();

        if (Files.exists(RUTA_DATA) && Files.size(RUTA_DATA) > 0) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(RUTA_DATA.toFile()))) {
                while (true) {
                    lista.add((Consola) in.readObject());
                }
            } catch (EOFException e) {

            }
        }
        lista.add(c);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RUTA_DATA.toFile(), false))) {
            for (Consola consola : lista) {
                oos.writeObject(consola);
            }
        }
    }

    public static void leer() throws IOException, ClassNotFoundException {
        if (!Files.exists(RUTA_DATA) || Files.size(RUTA_DATA) == 0) {
            System.out.println("El fichero está vacío o no existe");
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(RUTA_DATA.toFile()))) {
            while (true) {
                Consola c = (Consola) ois.readObject();
                System.out.println(c);
            }
        } catch (EOFException e) {
        }
    }

    public static void actualizar(String nombreBuscado) throws IOException {
        Scanner sc = new Scanner(System.in);
        int opcion;
        if (!Files.exists(RUTA_DATA) || Files.size(RUTA_DATA) == 0) {
            System.out.println("Llama a crear con un nuevo objeto");
            return;
        }
        ArrayList<Consola> lista = new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(RUTA_DATA.toFile()))) {
            while (true) {
                lista.add((Consola) in.readObject());
            }
        } catch (EOFException e) {

        } catch (ClassNotFoundException ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        boolean encontrada = false;
        for (Consola c : lista) {
            if (c.getNombre().equalsIgnoreCase(nombreBuscado)) {
                encontrada = true;
                System.out.println("Consola encontrada: " + c);
                System.out.println("Introduce los nuevos datos:");
                //Una vez encontrado usamos los sets de las clases
                System.out.print("Nuevo nombre: ");
                c.setNombre(sc.nextLine());

                System.out.print("Nueva capacidad (GB): ");
                c.setCapacidadGB(sc.nextInt());
                sc.nextLine(); // Limpiamos el salto de línea pendiente tras nextInt()

                System.out.print("Nueva clave parental (transient): ");
                c.setClaveParental(sc.nextLine());

                System.out.print("Nuevo modelo de mando: ");
                String nuevoModeloMando = sc.nextLine();

                System.out.print("¿El mando es inalámbrico? (true/false): ");
                boolean esInalambrico = sc.nextBoolean();
                sc.nextLine(); // Limpiamos el buffer

                c.setMando(new Mando(nuevoModeloMando, esInalambrico));
                break; // Salimos del bucle porque ya la hemos actualizado
            }
        }
        if (encontrada) {
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(RUTA_DATA.toFile(), false))) {
                for (Consola c : lista) {
                    out.writeObject(c);
                }
            }
            System.out.println("Consola actualizada correctamente.");
        } else {
            System.out.println("No se encontró ninguna consola con ese nombre.");
        }
    }

    public static void borrar(String nombreABorrar) throws IOException, ClassNotFoundException {
        if (!Files.exists(RUTA_DATA) || Files.size(RUTA_DATA) == 0) {
            System.out.println("No hay nada que borrar.");
            return;
        }

        ArrayList<Consola> supervivientes = new ArrayList<>();

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(RUTA_DATA.toFile()))) {
            while (true) {
                Consola c = (Consola) in.readObject();
                if (!c.getNombre().equalsIgnoreCase(nombreABorrar)) {
                    supervivientes.add(c);
                }
            }
        } catch (EOFException e) {

        }
        if (supervivientes.isEmpty()) {
            new FileOutputStream(RUTA_DATA.toFile()).close();
        } else {
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(RUTA_DATA.toFile(), false))) {
                for (Consola c : supervivientes) {
                    out.writeObject(c);
                }
            }
        }
    }

    public static void exportarJson() throws IOException, ClassNotFoundException {
        ArrayList<Consola> lista = new ArrayList<>();
        if (Files.exists(RUTA_DATA) && Files.size(RUTA_DATA) > 0) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(RUTA_DATA.toFile()))) {
                while (true) {
                    lista.add((Consola) in.readObject());
                }
            } catch (EOFException e) {

            }
        }

        StringBuilder json = new StringBuilder("[\n");
        for (int i = 0; i < lista.size(); i++) {
            Consola c = lista.get(i);
            json.append("  {\n");
            json.append("    \"nombre\": \"").append(c.getNombre()).append("\",\n");
            json.append("    \"capacidadGB\": ").append(c.getCapacidadGB()).append(",\n");
            json.append("    \"claveParental_transient\": ")
                    .append(c.getClaveParental() == null ? "null" : "\"" + c.getClaveParental() + "\"").append(",\n");
            json.append("    \"totalConsolas_static\": ").append(Consola.getTotalConsolas()).append(",\n");
            json.append("    \"mando\": {\n");
            json.append("      \"modelo\": \"").append(c.getMando().getModelo()).append("\",\n");
            json.append("      \"inalambrico\": ").append(c.getMando().isInalambrico()).append("\n");
            json.append("    },\n");
            json.append("    \"juegos\": [\n");
            ArrayList<Juego> juegos = c.getJuegos();
            for (int j = 0; j < juegos.size(); j++) {
                Juego juego = juegos.get(j);
                json.append("      {\"titulo\": \"").append(juego.getTitulo())
                        .append("\", \"genero\": \"").append(juego.getGenero()).append("\"}");
                if (j < juegos.size() - 1) {
                    json.append(",");
                }
                json.append("\n");
            }

            json.append("    ]\n");
            json.append("  }");
            if (i < lista.size() - 1) {
                json.append(",");
            }
            json.append("\n");
        }
        json.append("]");

        Files.writeString(RUTA_JSON, json.toString());
        System.out.println("JSON generado correctamente en: " + RUTA_JSON.toAbsolutePath());
    }

    public static void expotarXML() throws IOException, ClassNotFoundException, ParserConfigurationException, TransformerException {
        if (!Files.exists(RUTA_DATA) || Files.size(RUTA_DATA) == 0) {
            System.out.println("No hay consolas guardadas en " + RUTA_DATA + " para exportar.");
            return;
        }
        ArrayList<Consola> lista = new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(RUTA_DATA.toFile()))) {
            while (true) {
                lista.add((Consola) in.readObject());
            }
        } catch (EOFException e) {
            // Fin de lectura del fichero
        }
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.newDocument();
        // 3. Creamos el nodo raíz <consolas>
        Element raiz = doc.createElement("consolas");
        doc.appendChild(raiz);

        // 4. Recorremos la lista y añadimos cada <consola> con su <mando> y sus <juegos>
        int id = 1;
        for (Consola c : lista) {
            Element consolaEl = doc.createElement("consola");
            consolaEl.setAttribute("id", String.valueOf(id++));
            raiz.appendChild(consolaEl);

            Element nombre = doc.createElement("nombre");
            nombre.setTextContent(c.getNombre());
            consolaEl.appendChild(nombre);

            Element capacidad = doc.createElement("capacidadGB");
            capacidad.setTextContent(String.valueOf(c.getCapacidadGB()));
            consolaEl.appendChild(capacidad);

            Element clave = doc.createElement("claveParental");
            clave.setTextContent(c.getClaveParental() == null ? "null" : c.getClaveParental());
            consolaEl.appendChild(clave);

            // Objeto compuesto Mando
            Element mandoEl = doc.createElement("mando");
            consolaEl.appendChild(mandoEl);

            Element modeloMando = doc.createElement("modelo");
            modeloMando.setTextContent(c.getMando().getModelo());
            mandoEl.appendChild(modeloMando);

            Element inalambrico = doc.createElement("inalambrico");
            inalambrico.setTextContent(String.valueOf(c.getMando().isInalambrico()));
            mandoEl.appendChild(inalambrico);

            // Lista de objetos Juego
            Element juegosEl = doc.createElement("juegos");
            consolaEl.appendChild(juegosEl);

            for (Juego j : c.getJuegos()) {
                Element juegoEl = doc.createElement("juego");
                juegosEl.appendChild(juegoEl);

                Element titulo = doc.createElement("titulo");
                titulo.setTextContent(j.getTitulo());
                juegoEl.appendChild(titulo);

                Element genero = doc.createElement("genero");
                genero.setTextContent(j.getGenero());
                juegoEl.appendChild(genero);
            }
        }

        // 5. Volcamos el árbol DOM en memoria al fichero XML usando Transformer
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(RUTA_XML.toFile());
        transformer.transform(source, result);

        System.out.println("XML generado correctamente en: " + RUTA_XML.toAbsolutePath());
    }

}
