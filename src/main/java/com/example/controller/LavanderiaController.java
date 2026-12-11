package com.example.controller;

import com.example.model.*;
import com.example.repository.PedidoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class LavanderiaController {

    private static final String TIPO_TODOS = "Todos";
    private static final String TIPO_NORMAL = "Lavado normal";
    private static final String TIPO_SECO = "Lavado en seco";

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private TableView<PedidoLavado> tblPedidos;
    @FXML private TableColumn<PedidoLavado, String> colCodigo;
    @FXML private TableColumn<PedidoLavado, String> colCliente;
    @FXML private TableColumn<PedidoLavado, String> colTipo;
    @FXML private TableColumn<PedidoLavado, String> colDetalle;
    @FXML private TableColumn<PedidoLavado, String> colPrendas;
    @FXML private TableColumn<PedidoLavado, String> colEstado;
    @FXML private TableColumn<PedidoLavado, String> colUrgente;
    @FXML private TableColumn<PedidoLavado, String> colTotal;

    @FXML private Label lblTotalPedidos;
    @FXML private Label lblSumaTotal;

    @FXML private VBox boxMensajes;
    @FXML private Label lblMensaje;

    private PedidoRepository repository;
    private final ObservableList<PedidoLavado> listaPedidos = FXCollections.observableArrayList();
    private FilteredList<PedidoLavado> pedidosFiltrados;

    public LavanderiaController() {
    }

    public LavanderiaController(PedidoRepository repository) {
        this.repository = repository;
    }

    public void setRepository(PedidoRepository repository) {
        this.repository = repository;
        cargarPedidos();
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosPorEstado();
        configurarFiltrosCombinados();
        if (repository != null) {
            cargarPedidos();
        }
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().toString()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetalleEspecifico()));
        colPrendas.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCantidadPrendas())));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colUrgente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().esUrgente() ? "Si" : "No"));
        colTotal.setCellValueFactory(d -> {
            String desc = d.getValue().isDescuentoCantidad() ? " (-10%)" : "";
            return new SimpleStringProperty(String.format("$%,.0f%s", d.getValue().calcularTotal(), desc));
        });
    }

    private void configurarEstilosPorEstado() {
        tblPedidos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(PedidoLavado item, boolean empty) {
                super.updateItem(item, empty);
                actualizarEstiloFila(this, item, empty);
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                actualizarEstiloFila(this, getItem(), isEmpty());
            }
        });
    }

    private void actualizarEstiloFila(TableRow<PedidoLavado> row, PedidoLavado item, boolean empty) {
        if (empty || item == null || item.getEstado() == null) {
            row.setStyle("");
            return;
        }
        if (row.isSelected()) {
            row.setStyle("-fx-background-color: #0284C7; -fx-text-background-color: #FFFFFF;");
            return;
        }
        String estado = item.getEstado();
        if (PedidoLavado.ESTADO_RECIBIDO.equalsIgnoreCase(estado)) {
            row.setStyle("-fx-background-color: #EBF5FB; -fx-text-background-color: #0C4A6E;");
        } else if (PedidoLavado.ESTADO_EN_PROCESO.equalsIgnoreCase(estado)) {
            row.setStyle("-fx-background-color: #FEF9E7; -fx-text-background-color: #78350F;");
        } else if (PedidoLavado.ESTADO_LISTO.equalsIgnoreCase(estado)) {
            row.setStyle("-fx-background-color: #EAFAF1; -fx-text-background-color: #14532D;");
        } else if (PedidoLavado.ESTADO_ENTREGADO.equalsIgnoreCase(estado)) {
            row.setStyle("-fx-background-color: #F1F5F9; -fx-text-background-color: #64748B;");
        } else {
            row.setStyle("");
        }
    }

    private void configurarFiltrosCombinados() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(TIPO_TODOS, TIPO_NORMAL, TIPO_SECO));
        cmbFiltroTipo.setValue(TIPO_TODOS);

        pedidosFiltrados = new FilteredList<>(listaPedidos, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        tblPedidos.setItems(pedidosFiltrados);
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().toLowerCase().trim();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        pedidosFiltrados.setPredicate(p -> {
            boolean coincideTipo = (tipoSeleccionado == null || TIPO_TODOS.equals(tipoSeleccionado))
                    || p.getTipo().equalsIgnoreCase(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || p.getCodigo().toLowerCase().contains(texto)
                    || p.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                    || p.getCliente().getRut().toLowerCase().contains(texto)
                    || p.getEstado().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });
    }

    public void cargarPedidos() {
        if (repository == null) {
            return;
        }
        try {
            listaPedidos.setAll(repository.obtenerTodos());
            tblPedidos.refresh();
            actualizarIndicadores();
            ocultarMensaje();
        } catch (SQLException e) {
            listaPedidos.clear();
            actualizarIndicadores();
            mostrarErrorSQL("Error al leer los datos de la base de datos.", e);
        } catch (IllegalArgumentException | IllegalStateException e) {
            listaPedidos.clear();
            actualizarIndicadores();
            mostrarError("Hay un dato invalido guardado en la base de datos: " + e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        int cantidad = listaPedidos.size();
        double sumaTotal = listaPedidos.stream()
                .mapToDouble(PedidoLavado::calcularTotal)
                .sum();

        lblTotalPedidos.setText("Pedidos registrados: " + cantidad);
        lblSumaTotal.setText(String.format("Suma total: $%,.0f", sumaTotal));
    }

    @FXML
    private void onNuevoPedido() {
        abrirVentanaFormulario(null);
    }

    @FXML
    private void onEditar() {
        PedidoLavado seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un pedido de la tabla para editar.");
            return;
        }
        if (seleccionado.esEstadoEntregado()) {
            mostrarError("El pedido " + seleccionado.getCodigo() + " ya fue entregado y no se puede editar.");
            return;
        }
        abrirVentanaFormulario(seleccionado);
    }

    private void abrirVentanaFormulario(PedidoLavado pedidoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/view/lavanderia/formulario.fxml")
            );
            Scene scene = new Scene(loader.load(), 460, 660);

            FormularioPedidoController formController = loader.getController();
            formController.configurar(repository, pedidoEditar);

            Stage modal = new Stage();
            modal.setTitle(pedidoEditar == null ? "Registrar pedido" : "Editar pedido " + pedidoEditar.getCodigo());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setMinWidth(480);
            modal.setMinHeight(660);
            modal.setScene(scene);
            modal.showAndWait();

            PedidoLavado devuelto = formController.getResultadoPedido();
            if (devuelto != null) {
                cargarPedidos();
                String accion = (pedidoEditar == null) ? "registrado" : "actualizado";
                mostrarInfo("Pedido " + devuelto.getCodigo() + " " + accion + " correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        PedidoLavado seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un pedido de la tabla para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstado(seleccionado);
            tblPedidos.refresh();
            actualizarIndicadores();
            mostrarInfo("El pedido " + seleccionado.getCodigo() + " paso a estado: " + seleccionado.getEstado() + ".");
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarErrorSQL("No se pudo actualizar el estado del pedido.", e);
        }
    }

    @FXML
    private void onEliminar() {
        PedidoLavado seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un pedido de la tabla para eliminar.");
            return;
        }
        if (seleccionado.esEstadoEntregado()) {
            mostrarError("El pedido " + seleccionado.getCodigo() + " ya fue entregado y no se puede eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminacion");
        confirmacion.setHeaderText("Eliminar el pedido " + seleccionado.getCodigo());
        confirmacion.setContentText("Cliente: " + seleccionado.getCliente().getNombreCompleto()
                + " Esta accion no se puede deshacer.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            String codigoEliminado = seleccionado.getCodigo();
            repository.eliminarPedido(seleccionado);
            cargarPedidos();
            mostrarInfo("Pedido " + codigoEliminado + " eliminado correctamente.");
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarErrorSQL("No se pudo eliminar el pedido.", e);
        }
    }

    @FXML
    private void onLimpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroTipo.setValue(TIPO_TODOS);
    }

    private void mostrarErrorSQL(String prefijo, SQLException e) {
        String detalle = prefijo + " Codigo SQL: " + e.getErrorCode()
                + ", estado: " + (e.getSQLState() != null ? e.getSQLState() : "N/A")
                + ". " + e.getMessage();
        mostrarError(detalle);
    }

    private void mostrarError(String mensaje) {
        boxMensajes.setStyle("-fx-background-color: #FDF2F2; -fx-border-color: #E5A9A9; -fx-border-width: 1; -fx-border-radius: 3; -fx-background-radius: 3;");
        lblMensaje.setStyle("-fx-text-fill: #991B1B; -fx-font-size: 12.5px;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarInfo(String mensaje) {
        boxMensajes.setStyle("-fx-background-color: #EDF7ED; -fx-border-color: #A5D6A7; -fx-border-width: 1; -fx-border-radius: 3; -fx-background-radius: 3;");
        lblMensaje.setStyle("-fx-text-fill: #1E4620; -fx-font-size: 12.5px;");
        lblMensaje.setText(mensaje);
    }

    private void ocultarMensaje() {
        boxMensajes.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        lblMensaje.setText("");
    }
}

