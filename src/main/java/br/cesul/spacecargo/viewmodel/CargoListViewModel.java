package br.cesul.spacecargo.viewmodel;

import br.cesul.spacecargo.model.CargoModel;
import br.cesul.spacecargo.repository.CargoRepository;
import br.cesul.spacecargo.utils.CargoValidators;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

/**
 * Gerenciar estado (items, loading, error) e regras de negócio.
 */
public class CargoListViewModel {

    // ESTADO DA TELA (PROPERTIES)
    // Declare 'items' como ObservableList<Cargo>
    // Declare 'loading' como BooleanProperty
    // Declare 'error' como StringProperty
    private final ObservableList<CargoModel> items;
    private final SimpleBooleanProperty loading;
    private SimpleStringProperty error;

    private final CargoRepository repo;

    public CargoListViewModel(CargoRepository repo) {
        this.repo = repo;
        // Inicialize as properties (FXCollections.observableArrayList(), SimpleBooleanProperty, etc)
        items = FXCollections.observableArrayList();
        loading = new SimpleBooleanProperty();
        error = new SimpleStringProperty();
    }

    /**
     * Carrega dados do banco para a tabela.
     */
    public void loadAll() {
        // 1. Set loading = true
        // 2. Limpe mensagens de erro
        // 3. Busque dados no repo e set em 'items' (items.setAll(...))
        // 4. finally: Set loading = false
        loading.set(true);
        try{
            List<CargoModel> lista = repo.findAll();
            items.setAll(lista);
        } catch(Throwable ignored) {

        } finally {
            loading.set(false);
        }
    }

    /**
     * Adiciona nova carga.
     */
    public void addNew(String desc, String dest, double weight) {
        // Validação (Use CargoValidators). Se inválido: set 'error' e return.
        //   - Descrição e Destino: notBlank / validDestination
        //   - Peso: validWeight
        boolean validacao = CargoValidators.notBlank(desc)
                && CargoValidators.validDestination(dest)
                && CargoValidators.validWeight(weight);
        if(validacao){
            loading.set(true);
            CargoModel cargo = new CargoModel();
            cargo.setDescription(desc);
            cargo.setDestination(dest);
            cargo.setWeight(weight);
            repo.save(cargo);
            loadAll();
        } else {
            error.set("Erro");
        }

        // Fluxo de Sucesso
        //   - loading = true
        //   - Instancie novo Cargo
        //   - repo.save()
        //   - Atualize a lista (repo.findAll())
        //   - finally: loading = false
    }

    /**
     * Alterna status frágil.
     */
    public void toggleFragile(String id) {
        // Chame repo.toggleFragile(id) e recarregue a lista.
        // Não esqueça de gerenciar o loading.
        loading.set(true);
        repo.toggleFragile(id);
        loadAll();
    }

    /**
     * Atualiza peso.
     */
    public void updateWeight(String id, double newWeight) {
        // Valide o peso com CargoValidators. Se ruim, erro e return.
        // Chame repo.updateWeight e recarregue.
        loading.set(true);
        //boolean result = CargoValidators.validWeight(newWeight);
        repo.updateWeight(id, newWeight);
        loadAll();

    }

    // GETTERS DAS PROPERTIES (Para o Controller fazer Bind)

    // Pode ser gerado com o botão direito > generate > getters
    // mas atente-se aos nomes

    public ObservableList<CargoModel> getItems() {
        return items;
    }

    public BooleanProperty loadingProperty() {
        return loading;
    }

    public StringProperty errorProperty() {
        return error;
    }
}