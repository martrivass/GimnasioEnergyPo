package cl.duoc.energy.controller;

import cl.duoc.energy.dao.PersistenciaException;
import cl.duoc.energy.model.*;
import cl.duoc.energy.repository.ServicioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class MainController {


    @FXML private Label lblTotalRegistrados;
    @FXML private Label lblSumaTotalCLP;
    @FXML private Label lblCuposActivos;


    @FXML private TextField txtBuscar;


    @FXML private TableView<ServicioGimnasio> tblServicios;
    @FXML private TableColumn<ServicioGimnasio, String> colCodigo;
    @FXML private TableColumn<ServicioGimnasio, String> colTipo;
    @FXML private TableColumn<ServicioGimnasio, String> colDetalle;
    @FXML private TableColumn<ServicioGimnasio, String> colSocio;
    @FXML private TableColumn<ServicioGimnasio, String> colDuracion;
    @FXML private TableColumn<ServicioGimnasio, String> colJornada;
    @FXML private TableColumn<ServicioGimnasio, String> colEvaluacion;
    @FXML private TableColumn<ServicioGimnasio, String> colEstado;
    @FXML private TableColumn<ServicioGimnasio, String> colHoras;
    @FXML private TableColumn<ServicioGimnasio, String> colCosto;

    @FXML private TextArea txtResumen;

    private ServicioRepository repository;
    private final ObservableList<ServicioGimnasio> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<ServicioGimnasio> listaFiltrada;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoInscripcion()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoNombre()));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetalleEspecifico()));
        colSocio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSocio().toString()));
        colDuracion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDuracionMeses() + " meses"));
        colJornada.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJornadaAcceso()));
        colEvaluacion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isEvaluacionFisica() ? "Sí" : "No"));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colHoras.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().calcularHorasMensualesEstimadas() + " hrs/mes"));
        colCosto.setCellValueFactory(d -> new SimpleStringProperty(String.format("$%,d CLP", d.getValue().getCostoCalculado())));

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tblServicios.setItems(listaFiltrada);

        // Búsqueda en tiempo real por código o por dato del socio (RUT o nombre)
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltroTiempoReal(newVal));

        tblServicios.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, nuevoSel) -> {
            if (nuevoSel != null) {
                txtResumen.setText(nuevoSel.generarResumenPlan());
            }
        });
    }

    public void setRepository(ServicioRepository repository) {
        this.repository = repository;
        refrescarVista();
    }

    private void aplicarFiltroTiempoReal(String texto) {
        String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
        listaFiltrada.setPredicate(servicio -> {
            if (filtro.isEmpty()) {
                return true;
            }
            boolean coincideCodigo = servicio.getCodigoInscripcion().toLowerCase().contains(filtro);
            boolean coincideRut = servicio.getSocio().getRut().toLowerCase().contains(filtro);
            boolean coincideNombre = servicio.getSocio().getNombreCompleto().toLowerCase().contains(filtro);
            return coincideCodigo || coincideRut || coincideNombre;
        });
    }

    @FXML
    public void onAbrirFormularioNuevo() {
        abrirFormularioSecundario(null);
    }


    @FXML
    public void onAbrirFormularioEditar() {
        ServicioGimnasio seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un servicio de la tabla para editar.");
            return;
        }
        abrirFormularioSecundario(seleccionado);
    }

    private void abrirFormularioSecundario(ServicioGimnasio servicioAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/energy/view/formulario-servicio.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/energy/css/estilos.css").toExternalForm());

            FormularioServicioController formController = loader.getController();
            formController.inicializarDatos(repository, servicioAEditar);

            Stage modal = new Stage();
            modal.setTitle(servicioAEditar == null ? "Registrar Nuevo Servicio" : "Editar Servicio " + servicioAEditar.getCodigoInscripcion());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tblServicios.getScene().getWindow());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            if (formController.isGuardadoExitoso()) {
                refrescarVista();
                if (formController.getServicioProcesado() != null) {
                    txtResumen.setText(formController.getServicioProcesado().generarResumenPlan());
                }
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo abrir el formulario secundario: " + e.getMessage());
        }
    }

    @FXML
    public void onAvanzarEstado() {
        ServicioGimnasio seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un servicio de la tabla para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstadoServicio(seleccionado.getCodigoInscripcion());
            refrescarVista();
            txtResumen.setText(seleccionado.generarResumenPlan());
        } catch (ValidacionNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "No se pudo cambiar el estado", e.getMessage());
        }
    }


    @FXML
    public void onEliminarServicio() {
        ServicioGimnasio seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un servicio de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el servicio " + seleccionado.getCodigoInscripcion() + "?");
        confirmacion.setContentText("Socio: " + seleccionado.getSocio() + " Plan: " + seleccionado.getTipoNombre() + " Esta acción eliminará el registro de la base de datos.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarServicio(seleccionado.getCodigoInscripcion());
                refrescarVista();
                txtResumen.clear();
            } catch (ValidacionNegocioException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }

    }

    @FXML
    public void onGenerarReporteGeneral() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE DE PLANES CONTRATADOS - GIMNASIO ENERGY === ");
        sb.append("Total de servicios registrados: ").append(repository.getTotalElementosRegistrados()).append(" ");
        sb.append(String.format("Suma total valor calculado: $%,d CLP%n", repository.getSumaTotalCostosCLP()));
        sb.append(String.format("Cupos vigentes (no finalizados) -> Sala Máquinas: %d/20 | Clase Grupal: %d/12 | Entrenamiento Personal: %d/6%n%n",
                repository.contarActivosPorTipo("SALA_MAQUINAS"),
                repository.contarActivosPorTipo("CLASE_GRUPAL"),
                repository.contarActivosPorTipo("ENTRENAMIENTO_PERSONAL")));

        for (ServicioGimnasio s : repository.listarTodos()) {
            sb.append("• ").append(s.generarResumenPlan())
                    .append(" | Horas estimadas: ").append(s.calcularHorasMensualesEstimadas()).append(" hrs/mes");
        }
        txtResumen.setText(sb.toString());
    }

    private void refrescarVista() {
        listaMaestra.setAll(repository.listarTodos());
        aplicarFiltroTiempoReal(txtBuscar.getText());
        tblServicios.refresh();


        lblTotalRegistrados.setText("Elementos registrados: " + repository.getTotalElementosRegistrados());
        lblSumaTotalCLP.setText(String.format("Suma total: $%,d CLP", repository.getSumaTotalCostosCLP()));
        lblCuposActivos.setText(String.format("Cupos vigentes: Sala %d/20 | Grupal %d/12 | Personal %d/6",
                repository.contarActivosPorTipo("SALA_MAQUINAS"),
                repository.contarActivosPorTipo("CLASE_GRUPAL"),
                repository.contarActivosPorTipo("ENTRENAMIENTO_PERSONAL")));
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
