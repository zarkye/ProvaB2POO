package br.cesul.spacecargo.view;

import br.cesul.spacecargo.model.CargoModel;
import br.cesul.spacecargo.repository.CargoRepository;
import br.cesul.spacecargo.viewmodel.CargoListViewModel;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import static br.cesul.spacecargo.config.MongoConfig.database;

/**
 * Apenas liga a tela à ViewModel (Bindings).
 * NÃO implemente regras de negócio aqui.
 */
public class SpaceCargoView {

    @FXML private TextField txtDesc;
    @FXML private TextField txtDest;
    @FXML private Spinner<Double> spnWeight;

    @FXML private TableView<CargoModel> table;
    @FXML private TableColumn<CargoModel, String> colDesc;
    @FXML private TableColumn<CargoModel, String> colDest;
    @FXML private TableColumn<CargoModel, Double> colWeight;
    @FXML private TableColumn<CargoModel, Boolean> colFragile;

    @FXML private ProgressIndicator progress;
    @FXML private Label lblError;

    private CargoListViewModel vm;

    @FXML
    public void initialize() {
        // Configuração inicial do Spinner
        spnWeight.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0.1, 1000.0, 10.0, 0.5));
        // Instancie o Repository e a ViewModel
        // var repo = ...
        // vm = ...
        var repo = new CargoRepository(database());
        vm = new CargoListViewModel(repo);

        table.setItems(vm.getItems());
        progress.visibleProperty().bind(vm.loadingProperty());
        lblError.textProperty().bind(vm.errorProperty());
        // Faça os Bindings (Ligar Propriedades da VM -> Componentes da Tela)
        // - table.setItems(...)
        // - progress.visibleProperty().bind(...)
        // - lblError.textProperty().bind(...)
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colDest.setCellValueFactory(new PropertyValueFactory<>("destination"));
        colWeight.setCellValueFactory(new PropertyValueFactory<>("weight"));
        colFragile.setCellValueFactory(new PropertyValueFactory<>("fragile"));
        // Configure as colunas da tabela (CellValueFactory)
        // colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        // ... faça para as outras
        vm.loadAll();

        // Carregue os dados iniciais (vm.loadAll())
    }

    @FXML
    public void onAdd() {
        // Chame vm.addNew() passando os valores dos campos (txtDesc.getText(), etc)
        vm.addNew(txtDesc.getText(), txtDest.getText(), spnWeight.getValue());
    }

    @FXML
    public void onToggle() {
        // Pegue o item selecionado na tabela (table.getSelectionModel().getSelectedItem())
        // Se não for nulo, chame vm.toggleFragile(selected.getId())
        CargoModel selected = table.getSelectionModel().getSelectedItem();
        if(selected != null){
            vm.toggleFragile(selected.getId());
        }
    }

    @FXML
    public void onUpdate() {
        // Pegue o item selecionado e chame vm.updateWeight com o valor do spinner
        CargoModel selected = table.getSelectionModel().getSelectedItem();
        if(selected != null){
            vm.updateWeight(selected.getId(), spnWeight.getValue());
        }
    }
}