/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.evenementiel;
import com.evenementiel.controller.MainController;
import com.evenementiel.util.DatabaseManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
/**
 *
 * @author raf
 */
public class MainApp extends Application {
    
    
    @Override
    public void start(Stage primaryStage){
        try{
            MainController controller = new MainController();
            Scene scene = new Scene(controller.createMainView(),900,600);
            primaryStage.setTitle("Gestion d'Événements");
            primaryStage.setScene(scene);
            primaryStage.show();
        }catch(Exception e)
        {
            e.printStackTrace();
        }

    }
    @Override
    public void stop(){
        DatabaseManager.closeConnection();
    }
    public static void main(String[] args)
    {
        launch(args);
    }
    
}
