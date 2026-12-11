package com.example.controller;

import com.example.model.*;
import com.example.repository.PedidoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class FormularioPedidoController {

    private static final String SELECCIONE = "Seleccione";
    private static final String TIPO_NORMAL = "Lavado normal";
    private static final String TIPO_SECO = "Lavado en seco";

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<Cliente> cmbClienteExistente;
    @FXML private Button btnNuevoCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private DatePicker dpFechaIngreso;
    @FXML private TextField txtPrendas;

    @FXML private VBox boxLavadoNormal;
    @FXML private TextField txtPesoKg;
    @FXML private ComboBox<String> cmbTipoSecado;

    @FXML private VBox boxLavadoSeco;
    @FXML private ComboBox<String> cmbCategoriaPrenda;
    @FXML private CheckBox chkAntimanchas;

    @FXML private Label lblErrorForm;
    @FXML private Button btnGuardar;

    private PedidoRepository repository;
    private PedidoLavado pedidoOriginal;
    private PedidoLavado resultadoPedido;
    private boolean modoEdicion = false;
    private boolean modoNuevoCliente = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(SELECCIONE, TIPO_NORMAL, TIPO_SECO));
        cmbTipo.setValue(SELECCIONE);
        cmbTipo.valueProperty().addListener((obs, oldV, newV) -> actualizarSubtipos(newV));
        actualizarSubtipos(SELECCIONE);

        cmbTipoSecado.setItems(FXCollections.observableArrayList("Aire libre", "Secadora"));
        cmbTipoSecado.setValue("Aire libre");

        cmbCategoriaPrenda.setItems(FXCollections.observableArrayList("Traje", "Abrigo", "Chaqueta"));
        cmbCategoriaPrenda.setValue("Traje");

        dpFechaIngreso.setValue(LocalDate.now());

        cmbClienteExistente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente c) {
                return c == null ? "" : c.getNombreCompleto() + " (" + c.getRut() + ")";
            }

            @Override
            public Cliente fromString(String s) {
                return null;
            }
        });

        cmbClienteExistente.valueProperty().addListener((obs, oldC, newC) -> {
            if (newC != null && !modoNuevoCliente) {
                rellenarCamposCliente(newC);
            }
        });

        lblErrorForm.setText("");
    }

    public void configurar(PedidoRepository repository, PedidoLavado pedidoEditar) {
        this.repository = repository;
        this.pedidoOriginal = pedidoEditar;
        this.modoEdicion = (pedidoEditar != null);

        cargarClientesDesdeRepo();

        if (modoEdicion) {
            lblTituloFormulario.setText("Editar pedido " + pedidoEditar.getCodigo());
            txtCodigo.setText(pedidoEditar.getCodigo());
            txtCodigo.setDisable(true);
            dpFechaIngreso.setValue(pedidoEditar.getFechaIngreso());
            txtPrendas.setText(String.valueOf(pedidoEditar.getCantidadPrendas()));
            cmbTipo.setValue(pedidoEditar.getTipo());

            Cliente cli = pedidoEditar.getCliente();
            rellenarCamposCliente(cli);
            seleccionarClienteEnCombo(cli.getRut());

            if (pedidoEditar instanceof LavadoNormal ln) {
                txtPesoKg.setText(String.valueOf(ln.getPesoKg()));
                cmbTipoSecado.setValue(ln.getTipoSecado());
            } else if (pedidoEditar instanceof LavadoSeco ls) {
                cmbCategoriaPrenda.setValue(ls.getCategoriaPrenda());
                chkAntimanchas.setSelected(ls.isTratamientoAntimanchas());
            }
        } else {
            lblTituloFormulario.setText("Registrar nuevo pedido");
        }
    }

    private void cargarClientesDesdeRepo() {
        if (repository == null) {
            return;
        }
        try {
            List<Cliente> clientes = repository.listarClientes();
            cmbClienteExistente.setItems(FXCollections.observableArrayList(clientes));
            if (!clientes.isEmpty() && !modoEdicion) {
                cmbClienteExistente.setValue(clientes.get(0));
            }
        } catch (SQLException e) {
            lblErrorForm.setText("No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    private void seleccionarClienteEnCombo(String rut) {
        for (Cliente c : cmbClienteExistente.getItems()) {
            if (c.getRut().equalsIgnoreCase(rut)) {
                cmbClienteExistente.setValue(c);
                return;
            }
        }
    }

    private void rellenarCamposCliente(Cliente c) {
        txtRut.setText(c.getRut());
        txtNombre.setText(c.getNombreCompleto());
        txtTelefono.setText(c.getTelefono());
    }

    @FXML
    private void onNuevoCliente() {
        modoNuevoCliente = true;
        cmbClienteExistente.setValue(null);
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtRut.requestFocus();
    }

    private void actualizarSubtipos(String tipo) {
        boolean esNormal = TIPO_NORMAL.equals(tipo);
        boolean esSeco = TIPO_SECO.equals(tipo);
        boxLavadoNormal.setDisable(!esNormal);
        boxLavadoSeco.setDisable(!esSeco);
    }

    @FXML
    private void onGuardar() {
        lblErrorForm.setText("");
        try {
            String tipo = cmbTipo.getValue();
            if (tipo == null || SELECCIONE.equals(tipo)) {
                throw new IllegalArgumentException("Debe seleccionar un tipo de servicio.");
            }

            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            if (modoNuevoCliente && repository != null) {
                repository.registrarCliente(cliente);
            }

            int prendas;
            try {
                prendas = Integer.parseInt(txtPrendas.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La cantidad de prendas debe ser un numero entero entre 1 y 30.");
            }

            String codigo = txtCodigo.getText();
            LocalDate fecha = dpFechaIngreso.getValue();

            PedidoLavado pedido;
            if (TIPO_NORMAL.equals(tipo)) {
                double pesoKg;
                try {
                    pesoKg = Double.parseDouble(txtPesoKg.getText().trim().replace(",", "."));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("El peso en kg debe ser un numero decimal entre 1,0 y 25,0.");
                }
                pedido = new LavadoNormal(codigo, fecha, prendas, cliente, pesoKg, cmbTipoSecado.getValue());
            } else {
                pedido = new LavadoSeco(codigo, fecha, prendas, cliente, cmbCategoriaPrenda.getValue(), chkAntimanchas.isSelected());
            }

            if (modoEdicion && pedidoOriginal != null) {
                pedido.setEstado(pedidoOriginal.getEstado());
                repository.editarPedido(pedido);
            } else {
                repository.registrarPedido(pedido);
            }

            this.resultadoPedido = pedido;
            cerrarVentana();
        } catch (IllegalArgumentException | IllegalStateException e) {
            lblErrorForm.setText(e.getMessage());
        } catch (SQLException e) {
            lblErrorForm.setText("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        this.resultadoPedido = null;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    public PedidoLavado getResultadoPedido() {
        return resultadoPedido;
    }
}
