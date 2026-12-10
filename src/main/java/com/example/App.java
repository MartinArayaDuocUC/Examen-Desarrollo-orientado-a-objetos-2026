package com.example;

import com.example.controller.LavanderiaController;
import com.example.dao.ClienteDAO;
import com.example.dao.ClienteDAOImpl;
import com.example.dao.PedidoDAO;
import com.example.dao.PedidoDAOImpl;
import com.example.repository.PedidoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        PedidoDAO pedidoDAO = new PedidoDAOImpl();
        ClienteDAO clienteDAO = new ClienteDAOImpl();
        PedidoRepository repository = new PedidoRepository(pedidoDAO, clienteDAO);

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/view/lavanderia/lavanderia.fxml")
        );
        Scene scene = new Scene(loader.load(), 1040, 720);
        scene.getStylesheets().add(
                getClass().getResource("/com/example/view/lavanderia/styles.css").toExternalForm()
        );

        LavanderiaController controller = loader.getController();
        controller.setRepository(repository);

        stage.setTitle("Lavanderia Expres CleanUp — Registro de pedidos");
        stage.setMinWidth(980);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
