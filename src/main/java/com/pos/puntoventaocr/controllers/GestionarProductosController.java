package com.pos.puntoventaocr.controllers;

import com.pos.puntoventaocr.dao.ProductoDAO;
import com.pos.puntoventaocr.dao.CategoriaDAO;
import com.pos.puntoventaocr.dao.BitacoraDAO;
import com.pos.puntoventaocr.models.Producto;
import com.pos.puntoventaocr.models.Categoria;
import com.pos.puntoventaocr.utils.AlertUtils;
import com.pos.puntoventaocr.utils.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.io.File;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class GestionarProductosController {

    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colCategoria;
    @FXML private TableColumn<Producto, String> colMarca;
    @FXML private TableColumn<Producto, BigDecimal> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, String> colEstado;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnActualizar;

    // Panel de detalles
    @FXML private ImageView imgProducto;
    @FXML private Label lblCodigo;
    @FXML private Label lblNombre;
    @FXML private Label lblDescripcion;
    @FXML private Label lblCategoria;
    @FXML private Label lblMarca;
    @FXML private Label lblPrecioCompra;
    @FXML private Label lblPrecioVenta;
    @FXML private Label lblStock;
    @FXML private Label lblStockMinimo;
    @FXML private Label lblUnidadMedida;
    @FXML private Label lblEstado;
    @FXML private Label lblFechaCreacion;
    @FXML private Label lblFechaModificacion;

    @FXML private Button btnAjustarStock;
    @FXML private Button btnCambiarPrecios;
    @FXML private Button btnDuplicar;

    // Barra de estado
    @FXML private Label lblTotalProductos;
    @FXML private Label lblProductosActivos;
    @FXML private Label lblBajoStock;
    @FXML private Label lblEstadoCarga;

    private ProductoDAO productoDAO;
    private CategoriaDAO categoriaDAO;
    private BitacoraDAO bitacoraDAO;
    private SessionManager sessionManager;
    private ObservableList<Producto> listaProductos;

    public void initialize() {
        productoDAO = new ProductoDAO();
        categoriaDAO = new CategoriaDAO();
        bitacoraDAO = new BitacoraDAO();
        sessionManager = SessionManager.getInstance();
        listaProductos = FXCollections.observableArrayList();

        configurarTabla();
        configurarEventos();
        configurarPermisos(); // Agregar configuración de permisos
        cargarDatos();
    }

    private void configurarTabla() {
        // Configurar columnas
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoBarras"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(cellData -> {
            Categoria cat = cellData.getValue().getCategoria();
            return new SimpleStringProperty(cat != null ? cat.getNombre() : "Sin categoría");
        });
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("cantidadStock"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        // Asociar datos a la tabla
        tablaProductos.setItems(listaProductos);

        // Listener para selección
        tablaProductos.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    mostrarDetallesProducto(newSelection);
                    btnEditar.setDisable(false);
                    btnEliminar.setDisable(false);
                } else {
                    limpiarDetalles();
                    btnEditar.setDisable(true);
                    btnEliminar.setDisable(true);
                }
            }
        );
    }

    private void configurarEventos() {
        // Búsqueda en tiempo real
        txtBuscar.textProperty().addListener((obs, oldText, newText) -> filtrarProductos());

        // Filtros
        cmbCategoria.setOnAction(e -> filtrarProductos());
        cmbEstado.setOnAction(e -> filtrarProductos());
    }

    private void cargarDatos() {
        try {
            // Cargar productos
            List<Producto> productos = productoDAO.obtenerTodos();
            listaProductos.setAll(productos);

            // Cargar categorías
            List<Categoria> categorias = categoriaDAO.obtenerActivas();
            cmbCategoria.getItems().clear();
            cmbCategoria.getItems().add(null); // Opción "Todas"
            cmbCategoria.getItems().addAll(categorias);

            // Configurar estados
            cmbEstado.getItems().clear();
            cmbEstado.getItems().addAll("Todos", "ACTIVO", "INACTIVO", "AGOTADO");
            cmbEstado.setValue("Todos");

            actualizarEstadisticas();
            lblEstadoCarga.setText("Datos cargados correctamente");

        } catch (Exception e) {
            AlertUtils.showError("Error", "Error cargando datos: " + e.getMessage());
            lblEstadoCarga.setText("Error cargando datos");
        }
    }

    private void filtrarProductos() {
        String textoBusqueda = txtBuscar.getText().toLowerCase().trim();
        Categoria categoriaSeleccionada = cmbCategoria.getValue();
        String estadoSeleccionado = cmbEstado.getValue();

        List<Producto> productosFiltrados = productoDAO.obtenerTodos().stream()
            .filter(p -> {
                // Filtro por texto
                if (!textoBusqueda.isEmpty()) {
                    return p.getNombre().toLowerCase().contains(textoBusqueda) ||
                           (p.getCodigoBarras() != null && p.getCodigoBarras().toLowerCase().contains(textoBusqueda)) ||
                           (p.getMarca() != null && p.getMarca().toLowerCase().contains(textoBusqueda));
                }
                return true;
            })
            .filter(p -> {
                // Filtro por categoría
                if (categoriaSeleccionada != null) {
                    return p.getCategoria() != null &&
                           p.getCategoria().getIdCategoria() == categoriaSeleccionada.getIdCategoria();
                }
                return true;
            })
            .filter(p -> {
                // Filtro por estado
                if (estadoSeleccionado != null && !"Todos".equals(estadoSeleccionado)) {
                    return estadoSeleccionado.equals(p.getEstado());
                }
                return true;
            })
            .toList();

        listaProductos.setAll(productosFiltrados);
        actualizarEstadisticas();
    }

    private void mostrarDetallesProducto(Producto producto) {
        if (producto == null) {
            limpiarDetalles();
            return;
        }

        lblCodigo.setText("Código: " + (producto.getCodigoBarras() != null ? producto.getCodigoBarras() : "N/A"));
        lblNombre.setText("Nombre: " + producto.getNombre());
        lblDescripcion.setText("Descripción: " + (producto.getDescripcionCorta() != null ? producto.getDescripcionCorta() : "N/A"));
        lblCategoria.setText("Categoría: " + (producto.getCategoria() != null ? producto.getCategoria().getNombre() : "Sin categoría"));
        lblMarca.setText("Marca: " + (producto.getMarca() != null ? producto.getMarca() : "N/A"));
        lblPrecioCompra.setText("Precio Compra: $" + producto.getPrecioCompra());
        lblPrecioVenta.setText("Precio Venta: $" + producto.getPrecioVenta());
        lblStock.setText("Stock: " + producto.getCantidadStock());
        lblStockMinimo.setText("Stock Mínimo: " + producto.getStockMinimo());
        lblUnidadMedida.setText("Unidad: " + producto.getUnidadMedida());
        lblEstado.setText("Estado: " + producto.getEstadoDisplay());

        // Cargar imagen del producto
        if (producto.getRutaImagen() != null && !producto.getRutaImagen().isEmpty()) {
            try {
                File archivoImagen = new File(producto.getRutaImagen());
                if (archivoImagen.exists()) {
                    Image imagen = new Image(archivoImagen.toURI().toString());
                    imgProducto.setImage(imagen);
                } else {
                    imgProducto.setImage(null);
                }
            } catch (Exception e) {
                imgProducto.setImage(null);
                System.err.println("Error cargando imagen del producto: " + e.getMessage());
            }
        } else {
            imgProducto.setImage(null);
        }

        if (producto.getFechaCreacion() != null) {
            lblFechaCreacion.setText("Creado: " + producto.getFechaCreacion().toString());
        }
        if (producto.getFechaModificacion() != null) {
            lblFechaModificacion.setText("Modificado: " + producto.getFechaModificacion().toString());
        }
    }

    private void limpiarDetalles() {
        lblCodigo.setText("Código: -");
        lblNombre.setText("Nombre: -");
        lblDescripcion.setText("Descripción: -");
        lblCategoria.setText("Categoría: -");
        lblMarca.setText("Marca: -");
        lblPrecioCompra.setText("Precio Compra: -");
        lblPrecioVenta.setText("Precio Venta: -");
        lblStock.setText("Stock: -");
        lblStockMinimo.setText("Stock Mínimo: -");
        lblUnidadMedida.setText("Unidad: -");
        lblEstado.setText("Estado: -");
        lblFechaCreacion.setText("Creado: -");
        lblFechaModificacion.setText("Modificado: -");
    }

    private void actualizarEstadisticas() {
        int total = listaProductos.size();
        long activos = listaProductos.stream().filter(p -> "ACTIVO".equals(p.getEstado())).count();
        long bajoStock = listaProductos.stream().filter(Producto::hasBajoStock).count();

        lblTotalProductos.setText("Total productos: " + total);
        lblProductosActivos.setText("Activos: " + activos);
        lblBajoStock.setText("Bajo stock: " + bajoStock);
    }

    private void configurarPermisos() {
        // Verificar permisos del usuario actual
        if (sessionManager.getUsuarioActual() != null) {
            String rol = sessionManager.getUsuarioActual().getNombreRol().toUpperCase();

            if ("CAJERO".equals(rol)) {
                // El cajero solo puede consultar productos, no modificar
                btnNuevo.setDisable(true);
                btnEditar.setDisable(true);
                btnEliminar.setDisable(true);
                btnAjustarStock.setDisable(true);
                btnCambiarPrecios.setDisable(true);
                btnDuplicar.setDisable(true);

                // Cambiar tooltip para informar al usuario
                btnNuevo.setTooltip(new Tooltip("Sin permisos para crear productos"));
                btnEditar.setTooltip(new Tooltip("Sin permisos para editar productos"));
                btnEliminar.setTooltip(new Tooltip("Sin permisos para eliminar productos"));
                btnAjustarStock.setTooltip(new Tooltip("Sin permisos para ajustar stock"));
                btnCambiarPrecios.setTooltip(new Tooltip("Sin permisos para cambiar precios"));
                btnDuplicar.setTooltip(new Tooltip("Sin permisos para duplicar productos"));
            }
        }
    }

    @FXML
    private void nuevoProducto() {
        try {
            System.out.println("=== DIAGNÓSTICO CARGA FXML ===");

            // Verificar diferentes rutas posibles
            String[] rutasPosibles = {
                    "/fxml/productos/nuevo_producto.fxml",
                    "/com/pos/puntoventaocr/fxml/productos/nuevo_producto.fxml",
                    "nuevo_producto.fxml",
                    "/nuevo_producto.fxml",
                    "fxml/productos/nuevo_producto.fxml"
            };

            FXMLLoader loader = null;
            DialogPane dialogPane = null;

            for (String ruta : rutasPosibles) {
                try {
                    System.out.println("Intentando cargar: " + ruta);
                    java.net.URL url = getClass().getResource(ruta);
                    System.out.println("URL encontrada: " + url);

                    if (url != null) {
                        loader = new FXMLLoader(url);
                        dialogPane = loader.load();
                        System.out.println("ÉXITO cargando: " + ruta);
                        break;
                    } else {
                        System.out.println("No encontrado: " + ruta);
                    }
                } catch (Exception e) {
                    System.out.println("Error cargando " + ruta + ": " + e.getMessage());
                }
            }

            if (dialogPane == null) {
                // Si no se pudo cargar ninguna ruta, mostrar información del classpath
                System.out.println("\n=== INFORMACIÓN DEL CLASSPATH ===");
                try {
                    java.net.URL baseUrl = getClass().getResource("/");
                    System.out.println("Base del classpath: " + baseUrl);

                    // Buscar archivos FXML en el classpath
                    java.io.File baseDir = new java.io.File(baseUrl.toURI());
                    buscarArchivos(baseDir, ".fxml");

                } catch (Exception e) {
                    System.out.println("Error explorando classpath: " + e.getMessage());
                }

                AlertUtils.showError("Error",
                        "No se pudo encontrar el archivo nuevo_producto.fxml\n" +
                                "Verifique que el archivo existe en la carpeta correcta.\n" +
                                "Revise la consola para más detalles.");
                return;
            }

            NuevoProductoController controller = loader.getController();

            // Crear y configurar el diálogo
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Nuevo Producto");
            dialog.setHeaderText("Crear un nuevo producto");

            // Mostrar el diálogo y procesar el resultado
            Optional<ButtonType> result = dialog.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                Producto nuevoProducto = controller.obtenerProducto();
                if (nuevoProducto != null) {
                    // Usar el método que devuelve String
                    String resultado = productoDAO.guardar(nuevoProducto);

                    if ("OK".equals(resultado)) {
                        AlertUtils.showInfo("Éxito", "Producto creado correctamente");

                        // Registrar en bitácora
                        Integer idUsuario = SessionManager.getInstance().getCurrentUserId();
                        if (idUsuario != null && idUsuario > 0) {
                            bitacoraDAO.registrarCreacionProducto(idUsuario, nuevoProducto.getNombre(),
                                    nuevoProducto.getCodigoBarras());
                        }

                        actualizarLista();

                        // Seleccionar el producto recién creado
                        for (Producto p : listaProductos) {
                            if (p.getIdProducto() == nuevoProducto.getIdProducto()) {
                                tablaProductos.getSelectionModel().select(p);
                                break;
                            }
                        }
                    } else {
                        // Mostrar el mensaje de error específico del DAO
                        AlertUtils.showError("Error al crear producto", resultado);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("=== ERROR COMPLETO ===");
            e.printStackTrace();
            AlertUtils.showError("Error", "Error abriendo diálogo de nuevo producto: " + e.getMessage());
        }
    }

    // Método auxiliar para buscar archivos
    private void buscarArchivos(java.io.File directorio, String extension) {
        if (directorio.exists() && directorio.isDirectory()) {
            java.io.File[] archivos = directorio.listFiles();
            if (archivos != null) {
                for (java.io.File archivo : archivos) {
                    if (archivo.isDirectory()) {
                        System.out.println(archivo.getAbsolutePath());
                        buscarArchivos(archivo, extension);
                    } else if (archivo.getName().endsWith(extension)) {
                        System.out.println(archivo.getAbsolutePath());
                    }
                }
            }
        }
    }

    @FXML
    private void editarProducto() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            AlertUtils.showWarning("Selección", "Seleccione un producto para editar");
            return;
        }

        try {
            // Crear una copia del producto para evitar modificar el original si hay errores
            Producto productoParaEditar = crearCopiaProducto(seleccionado);

            // Guardar datos anteriores para bitácora
            String datosAnteriores = String.format("{\"nombre\":\"%s\",\"precio_venta\":%s,\"stock\":%d}",
                    seleccionado.getNombre(), seleccionado.getPrecioVenta(), seleccionado.getCantidadStock());

            // Cargar el FXML del diálogo
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/productos/nuevo_producto.fxml"));
            DialogPane dialogPane = loader.load();

            NuevoProductoController controller = loader.getController();
            controller.setProducto(productoParaEditar);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Editar Producto");
            dialog.setHeaderText("Modificar información del producto");

            // Configurar el botón OK
            Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
            okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
                event.consume(); // Prevenir cierre automático

                // Procesar actualización
                if (controller.procesarGuardado()) {
                    // Registrar en bitácora
                    try {
                        Integer idUsuario = SessionManager.getInstance().getCurrentUserId();
                        if (idUsuario != null && idUsuario > 0) {
                            String datosNuevos = String.format("{\"nombre\":\"%s\",\"precio_venta\":%s,\"stock\":%d}",
                                    productoParaEditar.getNombre(), productoParaEditar.getPrecioVenta(), productoParaEditar.getCantidadStock());
                            bitacoraDAO.registrarModificacionProducto(idUsuario, productoParaEditar.getNombre(),
                                    datosAnteriores, datosNuevos);
                        }
                    } catch (Exception e) {
                        System.err.println("Error registrando en bitácora: " + e.getMessage());
                    }

                    // Cerrar diálogo y actualizar lista
                    dialog.close();
                    actualizarLista();

                    // Mantener la selección
                    for (Producto p : listaProductos) {
                        if (p.getIdProducto() == productoParaEditar.getIdProducto()) {
                            tablaProductos.getSelectionModel().select(p);
                            break;
                        }
                    }
                }
            });

            dialog.showAndWait();

        } catch (Exception e) {
            System.err.println("Error completo en editarProducto:");
            e.printStackTrace();
            AlertUtils.showError("Error", "Error abriendo diálogo de edición: " + e.getMessage());
        }
    }

    // Método auxiliar para crear una copia del producto
    private Producto crearCopiaProducto(Producto original) {
        Producto copia = new Producto();
        copia.setIdProducto(original.getIdProducto());
        copia.setCodigoBarras(original.getCodigoBarras());
        copia.setCodigoInterno(original.getCodigoInterno());
        copia.setNombre(original.getNombre());
        copia.setDescripcionCorta(original.getDescripcionCorta());
        copia.setDescripcionLarga(original.getDescripcionLarga());
        copia.setCategoria(original.getCategoria());
        copia.setMarca(original.getMarca());
        copia.setPrecioCompra(original.getPrecioCompra());
        copia.setPrecioVenta(original.getPrecioVenta());
        copia.setCantidadStock(original.getCantidadStock());
        copia.setStockMinimo(original.getStockMinimo());
        copia.setUnidadMedida(original.getUnidadMedida());
        copia.setRutaImagen(original.getRutaImagen());
        copia.setEstado(original.getEstado());
        copia.setFechaCreacion(original.getFechaCreacion());
        copia.setFechaModificacion(original.getFechaModificacion());
        copia.setCreadoPor(original.getCreadoPor());
        copia.setModificadoPor(original.getModificadoPor());
        return copia;
    }

    @FXML
    private void eliminarProducto() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            AlertUtils.showWarning("Selección", "Seleccione un producto para eliminar");
            return;
        }

        Optional<ButtonType> resultado = AlertUtils.showConfirmation("Confirmar", "¿Está seguro de eliminar el producto: " + seleccionado.getNombre() + "?");
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                if (productoDAO.eliminar(seleccionado.getIdProducto())) {
                    AlertUtils.showInfo("Éxito", "Producto eliminado correctamente");

                    // Registrar en bitácora
                    Integer idUsuario = SessionManager.getInstance().getCurrentUserId();
                    if (idUsuario != null && idUsuario > 0) {
                        bitacoraDAO.registrarEliminacionProducto(idUsuario, seleccionado.getNombre(),
                            seleccionado.getCodigoBarras());
                    }

                    actualizarLista();
                } else {
                    AlertUtils.showError("Error", "No se pudo eliminar el producto");
                }
            } catch (Exception e) {
                AlertUtils.showError("Error", "Error eliminando producto: " + e.getMessage());
            }
        }
    }

    @FXML
    private void actualizarLista() {
        cargarDatos();
    }

    @FXML
    private void ajustarStock() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            AlertUtils.showWarning("Selección", "Seleccione un producto para ajustar el stock");
            return;
        }

        try {
            // Cargar el FXML del diálogo
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/productos/ajustar_stock.fxml"));
            DialogPane dialogPane = loader.load();

            AjustarStockController controller = loader.getController();
            controller.setProducto(seleccionado);

            // Crear y configurar el diálogo
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Ajustar Stock");
            dialog.setHeaderText("Ajuste de inventario - " + seleccionado.getNombre());

            // Mostrar el diálogo y procesar el resultado
            Optional<ButtonType> result = dialog.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (controller.aplicarAjuste()) {
                    actualizarLista();

                    // Mantener la selección en el producto actualizado
                    for (Producto p : listaProductos) {
                        if (p.getIdProducto() == seleccionado.getIdProducto()) {
                            tablaProductos.getSelectionModel().select(p);
                            break;
                        }
                    }
                }
            }

        } catch (Exception e) {
            AlertUtils.showError("Error", "Error abriendo diálogo de ajuste de stock: " + e.getMessage());
        }
    }

    @FXML
    private void cambiarPrecios() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            AlertUtils.showWarning("Selección", "Seleccione un producto para cambiar precios");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/productos/nuevo_producto.fxml"));
            DialogPane dialogPane = loader.load();

            NuevoProductoController controller = loader.getController();
            controller.setProducto(seleccionado);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Cambiar Precios");
            dialog.setHeaderText("Actualizar precios - " + seleccionado.getNombre());

            Optional<ButtonType> result = dialog.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                Producto productoEditado = controller.obtenerProducto();
                if (productoEditado != null) {
                    // Usar el método actualizar que devuelve String
                    String resultado = productoDAO.actualizar(productoEditado);

                    if ("OK".equals(resultado)) {
                        AlertUtils.showInfo("Éxito", "Precios actualizados correctamente");
                        actualizarLista();

                        // Mantener la selección
                        for (Producto p : listaProductos) {
                            if (p.getIdProducto() == productoEditado.getIdProducto()) {
                                tablaProductos.getSelectionModel().select(p);
                                break;
                            }
                        }
                    } else {
                        // Mostrar el mensaje de error específico del DAO
                        AlertUtils.showError("Error al actualizar precios", resultado);
                    }
                }
            }

        } catch (Exception e) {
            AlertUtils.showError("Error", "Error abriendo diálogo de precios: " + e.getMessage());
        }
    }

    @FXML
    private void duplicarProducto() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            AlertUtils.showWarning("Selección", "Seleccione un producto para duplicar");
            return;
        }

        try {
            // Cargar el FXML del diálogo
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/productos/duplicar_producto.fxml"));
            DialogPane dialogPane = loader.load();

            DuplicarProductoController controller = loader.getController();
            controller.setProductoOriginal(seleccionado);

            // Crear y configurar el diálogo
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Duplicar Producto");
            dialog.setHeaderText("Crear copia de: " + seleccionado.getNombre());

            // Mostrar el diálogo y procesar el resultado
            Optional<ButtonType> result = dialog.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                Producto productoDuplicado = controller.crearProductoDuplicado();
                if (productoDuplicado != null) {
                    // Usar el método guardar que devuelve String
                    String resultado = productoDAO.guardar(productoDuplicado);

                    if ("OK".equals(resultado)) {
                        String resumen = controller.getResumenDuplicacion();
                        AlertUtils.showInfo("Éxito", "Producto duplicado correctamente\n\n" + resumen);
                        actualizarLista();

                        // Seleccionar el producto duplicado
                        for (Producto p : listaProductos) {
                            if (p.getIdProducto() == productoDuplicado.getIdProducto()) {
                                tablaProductos.getSelectionModel().select(p);
                                break;
                            }
                        }
                    } else {
                        // Mostrar el mensaje de error específico del DAO
                        AlertUtils.showError("Error al duplicar producto", resultado);
                    }
                }
            }

        } catch (Exception e) {
            AlertUtils.showError("Error", "Error abriendo diálogo de duplicación: " + e.getMessage());
        }
    }
}
