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

    public void inicializarDatos(ServicioRepository repository, ServicioGimnasio servicioAEditar) {
        this.repository = repository;
        this.servicioOriginal = servicioAEditar;

        cmbSocioExistente.setItems(FXCollections.observableArrayList(repository.listarSocios()));
        if (!cmbSocioExistente.getItems().isEmpty()) {
            cmbSocioExistente.getSelectionModel().selectFirst();
        } else {
            rbSocioNuevo.setSelected(true);
            rbSocioExistente.setDisable(true);
        }

        if (servicioAEditar == null) {
            lblTituloFormulario.setText("Registrar Nuevo Servicio de Gimnasio");
            txtCodigo.setDisable(false);
            cmbEstado.setValue("Inscrito");
            cmbEstado.setDisable(true); // : Todo se registra en el primer estado
        } else {
            lblTituloFormulario.setText("Editar Servicio " + servicioAEditar.getCodigoInscripcion());
            txtCodigo.setText(servicioAEditar.getCodigoInscripcion());
            txtCodigo.setDisable(true);

            rbSocioExistente.setSelected(true);
            cmbSocioExistente.setValue(servicioAEditar.getSocio());

            spnDuracion.getValueFactory().setValue(servicioAEditar.getDuracionMeses());
            cmbJornada.setValue(servicioAEditar.getJornadaAcceso());
            chkEvaluacion.setSelected(servicioAEditar.isEvaluacionFisica());
            cmbEstado.setValue(servicioAEditar.getEstado());
            cmbEstado.setDisable(false);

            if (servicioAEditar instanceof SalaMaquinas sm) {
                cmbTipoServicio.setValue("Sala de Máquinas");
                spnDiasSemana.getValueFactory().setValue(sm.getDiasPorSemana());
                cmbNivelAcceso.setValue(sm.getNivelAcceso());
            } else if (servicioAEditar instanceof ClaseGrupal cg) {
                cmbTipoServicio.setValue("Clase Grupal");
                spnSesionesMensuales.getValueFactory().setValue(cg.getSesionesMensuales());
                cmbDisciplina.setValue(cg.getDisciplina());
            } else if (servicioAEditar instanceof EntrenamientoPersonal ep) {
                cmbTipoServicio.setValue("Entrenamiento Personal");
                spnHorasSemanales.getValueFactory().setValue(ep.getHorasSemanales());
                cmbObjetivo.setValue(ep.getObjetivo());
            }
            habilitarCamposPorTipo(cmbTipoServicio.getValue());
        }
    }

    private void actualizarModoSocio() {
        boolean esNuevo = rbSocioNuevo.isSelected();
        cmbSocioExistente.setDisable(esNuevo);
        boxNuevoSocio1.setDisable(!esNuevo);
        boxNuevoSocio2.setDisable(!esNuevo);
    }

    // Al elegir el tipo, solo quedan habilitados los datos propios de ese tipo
    private void habilitarCamposPorTipo(String tipo) {
        boolean esSala = "Sala de Máquinas".equals(tipo);
        boolean esClase = "Clase Grupal".equals(tipo);
        boolean esPersonal = "Entrenamiento Personal".equals(tipo);

        spnDiasSemana.setDisable(!esSala);
        cmbNivelAcceso.setDisable(!esSala);

        spnSesionesMensuales.setDisable(!esClase);
        cmbDisciplina.setDisable(!esClase);

        spnHorasSemanales.setDisable(!esPersonal);
        cmbObjetivo.setDisable(!esPersonal);
    }

    @FXML
    public void onGuardar() {
        try {
            boolean crearSocioNuevo = rbSocioNuevo.isSelected();
            Socio socioAsociado;
            if (crearSocioNuevo) {
                socioAsociado = new Socio(
                        txtRutSocio.getText(),
                        txtNombreSocio.getText(),
                        txtTelefonoSocio.getText(),
                        txtCorreoSocio.getText()
                );
            } else {
                socioAsociado = cmbSocioExistente.getValue();
                if (socioAsociado == null) {
                    throw new ValidacionNegocioException("Debe seleccionar un socio existente o marcar 'Registrar nuevo socio'.");
                }

            }


            String codigo = txtCodigo.getText();
            String tipo = cmbTipoServicio.getValue();
            int duracion = spnDuracion.getValue();
            String jornada = cmbJornada.getValue();
            boolean evalFisica = chkEvaluacion.isSelected();

            ServicioGimnasio objetoServicio = switch (tipo) {
                case "Sala de Máquinas" -> new SalaMaquinas(
                        codigo, socioAsociado, duracion, jornada, evalFisica,
                        spnDiasSemana.getValue(), cmbNivelAcceso.getValue()
                );
                case "Clase Grupal" -> new ClaseGrupal(
                        codigo, socioAsociado, duracion, jornada, evalFisica,
                        spnSesionesMensuales.getValue(), cmbDisciplina.getValue()
                );
                case "Entrenamiento Personal" -> new EntrenamientoPersonal(
                        codigo, socioAsociado, duracion, jornada, evalFisica,
                        spnHorasSemanales.getValue(), cmbObjetivo.getValue()
                );
                default -> throw new ValidacionNegocioException("Seleccione un tipo de servicio válido.");
            };

            if (servicioOriginal == null) {
                repository.registrarServicio(objetoServicio, crearSocioNuevo);
            } else {
                objetoServicio.setEstado(cmbEstado.getValue());
                repository.editarServicio(objetoServicio);
            }

            this.servicioProcesado = objetoServicio;
            this.guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionNegocioException | PersistenciaException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validación de datos");
            alert.setHeaderText("No se pudo guardar el registro");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    public ServicioGimnasio getServicioProcesado() {
        return servicioProcesado;
    }
}
