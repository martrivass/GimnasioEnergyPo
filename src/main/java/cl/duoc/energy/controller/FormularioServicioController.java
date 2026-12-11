package cl.duoc.energy.controller;

import cl.duoc.energy.dao.PersistenciaException;
import cl.duoc.energy.model.*;
import cl.duoc.energy.repository.ServicioRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class FormularioServicioController {

    @FXML private Label lblTituloFormulario;

    // Sección Socio (RF1: existente o nuevo en el momento)
    @FXML private RadioButton rbSocioExistente;
    @FXML private RadioButton rbSocioNuevo;
    @FXML private ComboBox<Socio> cmbSocioExistente;
    @FXML private HBox boxNuevoSocio1;
    @FXML private HBox boxNuevoSocio2;
    @FXML private TextField txtRutSocio;
    @FXML private TextField txtNombreSocio;
    @FXML private TextField txtTelefonoSocio;
    @FXML private TextField txtCorreoSocio;


    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipoServicio;
    @FXML private Spinner<Integer> spnDuracion;
    @FXML private ComboBox<String> cmbJornada;
    @FXML private CheckBox chkEvaluacion;
    @FXML private ComboBox<String> cmbEstado;


    @FXML private Spinner<Integer> spnDiasSemana;
    @FXML private ComboBox<String> cmbNivelAcceso;

    @FXML private Spinner<Integer> spnSesionesMensuales;
    @FXML private ComboBox<String> cmbDisciplina;

    @FXML private Spinner<Integer> spnHorasSemanales;
    @FXML private ComboBox<String> cmbObjetivo;

    private ServicioRepository repository;
    private ServicioGimnasio servicioOriginal;
    private ServicioGimnasio servicioProcesado;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        ToggleGroup grupoSocio = new ToggleGroup();
        rbSocioExistente.setToggleGroup(grupoSocio);
        rbSocioNuevo.setToggleGroup(grupoSocio);
        rbSocioExistente.setSelected(true);

        grupoSocio.selectedToggleProperty().addListener((obs, o, n) -> actualizarModoSocio());

        cmbTipoServicio.setItems(FXCollections.observableArrayList(
                "Sala de Máquinas", "Clase Grupal", "Entrenamiento Personal"
        ));
        cmbTipoServicio.getSelectionModel().selectFirst();

        spnDuracion.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 12, 1));
        cmbJornada.setItems(FXCollections.observableArrayList(ServicioGimnasio.JORNADAS_VALIDAS));
        cmbJornada.getSelectionModel().selectFirst();

        cmbEstado.setItems(FXCollections.observableArrayList(ServicioGimnasio.ESTADOS_ORDENADOS));
        cmbEstado.getSelectionModel().selectFirst();

        // Subtipo 1: SalaMaquinas
        spnDiasSemana.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 7, 3));
        cmbNivelAcceso.setItems(FXCollections.observableArrayList(SalaMaquinas.NIVELES_VALIDOS));
        cmbNivelAcceso.getSelectionModel().selectFirst();

        // Subtipo 2: ClaseGrupal
        spnSesionesMensuales.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 30, 8));
        cmbDisciplina.setItems(FXCollections.observableArrayList(ClaseGrupal.DISCIPLINAS_VALIDAS));
        cmbDisciplina.getSelectionModel().selectFirst();

        // Subtipo 3: EntrenamientoPersonal
        spnHorasSemanales.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 2));
        cmbObjetivo.setItems(FXCollections.observableArrayList(EntrenamientoPersonal.OBJETIVOS_VALIDOS));
        cmbObjetivo.getSelectionModel().selectFirst();

        cmbTipoServicio.valueProperty().addListener((obs, o, nuevoTipo) -> habilitarCamposPorTipo(nuevoTipo));
        habilitarCamposPorTipo("Sala de Máquinas");
        actualizarModoSocio();
    }

