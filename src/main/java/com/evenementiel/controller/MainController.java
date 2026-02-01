/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.evenementiel.controller;

import com.evenementiel.dao.EvenementDAO;
import com.evenementiel.dao.InscriptionDAO;
import com.evenementiel.dao.ParticipantDAO;
import com.evenementiel.model.Evenement;
import com.evenementiel.model.Inscription;
import com.evenementiel.model.Participant;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Optional;
import javafx.geometry.Orientation;

/**
 *
 * @author raf
 */
public class MainController {

    private EvenementDAO evenementDAO = new EvenementDAO();
    private ParticipantDAO participantDAO = new ParticipantDAO();
    private InscriptionDAO inscriptionDAO = new InscriptionDAO();

    private TabPane tabPane;
    private TableView<Evenement> evenementTable;
    private TableView<Participant> participantTable;
    private TableView<Inscription> inscriptionTable;
    private ObservableList<Evenement> evenements = FXCollections.observableArrayList();
    private ObservableList<Participant> participants = FXCollections.observableArrayList();
    private ObservableList<Inscription> inscriptions = FXCollections.observableArrayList();

    public TabPane createMainView() {
        tabPane = new TabPane();

        Tab evenementsTab = new Tab("Événements", createEvenementsView());
        evenementsTab.setClosable(false);

        Tab participantsTab = new Tab("Participants", createParticipantsView());
        participantsTab.setClosable(false);

        Tab inscriptionsTab = new Tab("Inscriptions", createInscriptionsView());
        inscriptionsTab.setClosable(false);

        Tab statistiquesTab = new Tab("Statistiques", createStatistiquesView());
        statistiquesTab.setClosable(false);

        tabPane.getTabs().addAll(evenementsTab, participantsTab, inscriptionsTab, statistiquesTab);

        loadData();

        return tabPane;
    }

    private VBox createEvenementsView() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        // Barre de filtrage
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        TextField lieuFilter = new TextField();
        lieuFilter.setPromptText("Filtrer par lieu");

        DatePicker dateFilter = new DatePicker();
        dateFilter.setPromptText("Filtrer par date");

        Button resetButton = new Button("Réinitialiser");
        resetButton.setOnAction(e -> {
            lieuFilter.clear();
            dateFilter.setValue(null);
            loadEvenements();
        });

        Button filterButton = new Button("Filtrer");
        filterButton.setOnAction(e -> {
            try {
                if (!lieuFilter.getText().isEmpty()) {
                    evenements.setAll(evenementDAO.findByLieu(lieuFilter.getText()));
                } else if (dateFilter.getValue() != null) {
                    evenements.setAll(evenementDAO.findByDate(dateFilter.getValue()));
                } else {
                    loadEvenements();
                }
            } catch (SQLException ex) {
                showError("Erreur lors du filtrage", ex.getMessage());
            }
        });

        filterBox.getChildren().addAll(
                new Label("Lieu:"), lieuFilter,
                new Label("Date:"), dateFilter,
                filterButton, resetButton
        );

        // Table
        evenementTable = new TableView<>();
        evenementTable.setItems(evenements);

        TableColumn<Evenement, String> titreCol = new TableColumn<>("Titre");
        titreCol.setCellValueFactory(new PropertyValueFactory<>("titre"));
        titreCol.setPrefWidth(200);

        TableColumn<Evenement, String> lieuCol = new TableColumn<>("Lieu");
        lieuCol.setCellValueFactory(new PropertyValueFactory<>("lieu"));
        lieuCol.setPrefWidth(150);

        TableColumn<Evenement, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(100);

        TableColumn<Evenement, Integer> capaciteCol = new TableColumn<>("Capacité");
        capaciteCol.setCellValueFactory(new PropertyValueFactory<>("capaciteMax"));
        capaciteCol.setPrefWidth(80);

        TableColumn<Evenement, String> tauxCol = new TableColumn<>("Taux");
        tauxCol.setCellFactory(column -> new TableCell<Evenement, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                } else {
                    Evenement evenement = getTableRow().getItem();
                    try {
                        int inscrits = inscriptionDAO.countParticipants(evenement.getId());
                        double taux = (double) inscrits / evenement.getCapaciteMax() * 100;
                        setText(String.format("%d/%d (%.0f%%)", inscrits, evenement.getCapaciteMax(), taux));
                    } catch (SQLException e) {
                        setText("Erreur");
                    }
                }
            }
        });
        tauxCol.setPrefWidth(120);

        evenementTable.getColumns().addAll(titreCol, lieuCol, dateCol, capaciteCol, tauxCol);

        // Boutons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        Button addButton = new Button("Ajouter");
        addButton.setOnAction(e -> showEvenementDialog(null));

        Button editButton = new Button("Modifier");
        editButton.setOnAction(e -> {
            Evenement selected = evenementTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEvenementDialog(selected);
            } else {
                showWarning("Sélectionner un événement");
            }
        });

        Button deleteButton = new Button("Supprimer");
        deleteButton.setOnAction(e -> {
            Evenement selected = evenementTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteEvenement(selected);
            } else {
                showWarning("Sélectionner un événement");
            }
        });

        buttonBox.getChildren().addAll(addButton, editButton, deleteButton);

        vbox.getChildren().addAll(filterBox, evenementTable, buttonBox);
        VBox.setVgrow(evenementTable, Priority.ALWAYS);

        return vbox;
    }

    private VBox createParticipantsView() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        // Barre de recherche
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher par nom ou email");

        Button searchButton = new Button("Rechercher");
        searchButton.setOnAction(e -> {
            String searchText = searchField.getText().trim();
            if (searchText.isEmpty()) {
                loadParticipants();
            } else {
                filterParticipants(searchText);
            }
        });

        Button resetSearchButton = new Button("Réinitialiser");
        resetSearchButton.setOnAction(e -> {
            searchField.clear();
            loadParticipants();
        });

        searchBox.getChildren().addAll(
                new Label("Recherche:"), searchField,
                searchButton, resetSearchButton
        );

        // Table
        participantTable = new TableView<>();
        participantTable.setItems(participants);

        TableColumn<Participant, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        nomCol.setPrefWidth(150);

        TableColumn<Participant, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

       
        participantTable.getColumns().addAll(nomCol, emailCol);

        // Boutons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        Button addButton = new Button("Ajouter");
        addButton.setOnAction(e -> showParticipantDialog(null));

        Button editButton = new Button("Modifier");
        editButton.setOnAction(e -> {
            Participant selected = participantTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showParticipantDialog(selected);
            } else {
                showWarning("Sélectionner un participant");
            }
        });

        Button deleteButton = new Button("Supprimer");
        deleteButton.setOnAction(e -> {
            Participant selected = participantTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteParticipant(selected);
            } else {
                showWarning("Sélectionner un participant");
            }
        });

        buttonBox.getChildren().addAll(addButton, editButton, deleteButton);

        vbox.getChildren().addAll(searchBox, participantTable, buttonBox);
        VBox.setVgrow(participantTable, Priority.ALWAYS);

        return vbox;
    }

    private VBox createInscriptionsView() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        // Barre de filtre
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        ComboBox<Evenement> evenementFilter = new ComboBox<>(evenements);
        evenementFilter.setPromptText("Filtrer par événement");

        ComboBox<Participant> participantFilter = new ComboBox<>(participants);
        participantFilter.setPromptText("Filtrer par participant");

        Button filterButton = new Button("Filtrer");
        filterButton.setOnAction(e -> {
            filterInscriptions(evenementFilter.getValue(), participantFilter.getValue());
        });

        Button resetButton = new Button("Réinitialiser");
        resetButton.setOnAction(e -> {
            evenementFilter.getSelectionModel().clearSelection();
            participantFilter.getSelectionModel().clearSelection();
            loadInscriptions();
        });

        filterBox.getChildren().addAll(
                new Label("Événement:"), evenementFilter,
                new Label("Participant:"), participantFilter,
                filterButton, resetButton
        );

        // Table
        inscriptionTable = new TableView<>();
        inscriptionTable.setItems(inscriptions);

        TableColumn<Inscription, String> evenementCol = new TableColumn<>("Événement");
        evenementCol.setCellValueFactory(new PropertyValueFactory<>("evenementNom"));
        evenementCol.setPrefWidth(200);

        TableColumn<Inscription, String> participantCol = new TableColumn<>("Participant");
        participantCol.setCellValueFactory(new PropertyValueFactory<>("participantNom"));
        participantCol.setPrefWidth(200);

        TableColumn<Inscription, LocalDate> dateInscriptionCol = new TableColumn<>("Date d'inscription");
        dateInscriptionCol.setCellValueFactory(new PropertyValueFactory<>("dateInscription"));
        dateInscriptionCol.setPrefWidth(130);

        inscriptionTable.getColumns().addAll(evenementCol, participantCol, dateInscriptionCol);

        // Boutons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        Button addButton = new Button("Ajouter");
        addButton.setOnAction(e -> showInscriptionDialog(null));

        Button deleteButton = new Button("Supprimer");
        deleteButton.setOnAction(e -> {
            Inscription selected = inscriptionTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteInscription(selected);
            } else {
                showWarning("Sélectionner une inscription");
            }
        });

        buttonBox.getChildren().addAll(addButton, deleteButton);

        vbox.getChildren().addAll(filterBox, inscriptionTable, buttonBox);
        VBox.setVgrow(inscriptionTable, Priority.ALWAYS);

        return vbox;
    }

    private VBox createStatistiquesView() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(15));
        vbox.setAlignment(Pos.CENTER);

        // Titre
        Label titleLabel = new Label("Statistiques des Événements");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Statistiques générales
        HBox statsBox = new HBox(20);
        statsBox.setAlignment(Pos.CENTER);

        Label totalEvenementsLabel = new Label("Total Événements:");
        Label totalEvenementsValue = new Label("0");
        totalEvenementsValue.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label totalParticipantsLabel = new Label("Total Participants:");
        Label totalParticipantsValue = new Label("0");
        totalParticipantsValue.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label totalInscriptionsLabel = new Label("Total Inscriptions:");
        Label totalInscriptionsValue = new Label("0");
        totalInscriptionsValue.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        statsBox.getChildren().addAll(
                totalEvenementsLabel, totalEvenementsValue,
                new Separator(Orientation.VERTICAL),
                totalParticipantsLabel, totalParticipantsValue,
                new Separator(Orientation.VERTICAL),
                totalInscriptionsLabel, totalInscriptionsValue
        );

        // Graphique à barres - Participants par événement
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Événements");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Nombre de participants");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Participants par Événement");
        barChart.setLegendVisible(false);
        barChart.setPrefHeight(400);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Participants");

        // Charger les données du graphique
        try {
            List<Evenement> allEvenements = evenementDAO.findAll();
            for (Evenement evenement : allEvenements) {
                int nbInscrits = inscriptionDAO.countParticipants(evenement.getId());
                series.getData().add(new XYChart.Data<>(
                        evenement.getTitre().length() > 15
                        ? evenement.getTitre().substring(0, 15) + "..."
                        : evenement.getTitre(),
                        nbInscrits
                ));
            }

            // Mise à jour des statistiques générales
            totalEvenementsValue.setText(String.valueOf(allEvenements.size()));
            totalParticipantsValue.setText(String.valueOf(participantDAO.findAll().size()));
            totalInscriptionsValue.setText(String.valueOf(inscriptionDAO.findAll().size()));

        } catch (SQLException e) {
            showError("Erreur de chargement des statistiques", e.getMessage());
        }

        barChart.getData().add(series);

        // Bouton de rafraîchissement
        Button refreshButton = new Button("Rafraîchir");
        refreshButton.setOnAction(e -> {
            refreshStatistiques(totalEvenementsValue, totalParticipantsValue,
                    totalInscriptionsValue, barChart);
        });

        vbox.getChildren().addAll(titleLabel, statsBox, barChart, refreshButton);

        return vbox;
    }

    private void refreshStatistiques(Label totalEvenements, Label totalParticipants,
            Label totalInscriptions, BarChart<String, Number> barChart) {
        try {
            // Mise à jour des statistiques
            totalEvenements.setText(String.valueOf(evenementDAO.findAll().size()));
            totalParticipants.setText(String.valueOf(participantDAO.findAll().size()));
            totalInscriptions.setText(String.valueOf(inscriptionDAO.findAll().size()));

            // Mise à jour du graphique
            barChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Participants");

            List<Evenement> allEvenements = evenementDAO.findAll();
            for (Evenement evenement : allEvenements) {
                int nbInscrits = inscriptionDAO.countParticipants(evenement.getId());
                series.getData().add(new XYChart.Data<>(
                        evenement.getTitre().length() > 15
                        ? evenement.getTitre().substring(0, 15) + "..."
                        : evenement.getTitre(),
                        nbInscrits
                ));
            }

            barChart.getData().add(series);

            showInfo("Statistiques rafraîchies avec succès");

        } catch (SQLException e) {
            showError("Erreur lors du rafraîchissement", e.getMessage());
        }
    }

    private void showEvenementDialog(Evenement evenement) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(evenement == null ? "Nouvel Événement" : "Modifier Événement");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titreField = new TextField();
        TextField lieuField = new TextField();
        DatePicker datePicker = new DatePicker();
        TextField capaciteField = new TextField();
        

        if (evenement != null) {
            titreField.setText(evenement.getTitre());
            lieuField.setText(evenement.getLieu());
            datePicker.setValue(evenement.getDate());
            capaciteField.setText(String.valueOf(evenement.getCapaciteMax()));
        }

        grid.add(new Label("Titre:"), 0, 0);
        grid.add(titreField, 1, 0);
        grid.add(new Label("Lieu:"), 0, 1);
        grid.add(lieuField, 1, 1);
        grid.add(new Label("Date:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("Capacité max:"), 0, 3);
        grid.add(capaciteField, 1, 3);
      

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        Button saveButton = new Button("Enregistrer");
        Button cancelButton = new Button("Annuler");

        saveButton.setOnAction(e -> {
            if (titreField.getText().trim().isEmpty()
                    || lieuField.getText().trim().isEmpty()
                    || datePicker.getValue() == null
                    || capaciteField.getText().trim().isEmpty()) {
                showWarning("Veuillez remplir tous les champs obligatoires");
                return;
            }

            try {
                int capacite = Integer.parseInt(capaciteField.getText().trim());
                if (capacite <= 0) {
                    showWarning("La capacité doit être supérieure à 0");
                    return;
                }

                Evenement newEvenement = new Evenement();
                newEvenement.setTitre(titreField.getText().trim());
                newEvenement.setLieu(lieuField.getText().trim());
                newEvenement.setDate(datePicker.getValue());
                newEvenement.setCapaciteMax(capacite);

                if (evenement == null) {
                    evenementDAO.create(newEvenement);
                    showInfo("Événement ajouté avec succès");
                } else {
                    newEvenement.setId(evenement.getId());
                    evenementDAO.update(newEvenement);
                    showInfo("Événement modifié avec succès");
                }

                loadEvenements();
                loadInscriptions();
                dialog.close();

            } catch (NumberFormatException ex) {
                showWarning("La capacité doit être un nombre valide");
            } catch (SQLException ex) {
                showError("Erreur lors de l'enregistrement", ex.getMessage());
            }
        });

        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(saveButton, cancelButton);

        VBox vbox = new VBox(10, grid, buttonBox);

        Scene scene = new Scene(vbox);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void showParticipantDialog(Participant participant) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(participant == null ? "Nouveau Participant" : "Modifier Participant");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nomField = new TextField();
        TextField emailField = new TextField();
  

        if (participant != null) {
            nomField.setText(participant.getNom());
            emailField.setText(participant.getEmail());
        }

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        Button saveButton = new Button("Enregistrer");
        Button cancelButton = new Button("Annuler");

        saveButton.setOnAction(e -> {
            if (nomField.getText().trim().isEmpty()
                    
                    || emailField.getText().trim().isEmpty()) {
                showWarning("Veuillez remplir les champs obligatoires");
                return;
            }

            try {
                Participant newParticipant = new Participant();
                newParticipant.setNom(nomField.getText().trim());
                newParticipant.setEmail(emailField.getText().trim());

                if (participant == null) {
                    participantDAO.create(newParticipant);
                    showInfo("Participant ajouté avec succès");
                } else {
                    newParticipant.setId(participant.getId());
                    participantDAO.update(newParticipant);
                    showInfo("Participant modifié avec succès");
                }

                loadParticipants();
                loadInscriptions();
                dialog.close();

            } catch (SQLException ex) {
                showError("Erreur lors de l'enregistrement", ex.getMessage());
            }
        });

        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(saveButton, cancelButton);

        VBox vbox = new VBox(10, grid, buttonBox);

        Scene scene = new Scene(vbox);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void showInscriptionDialog(Inscription inscription) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Nouvelle Inscription");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<Evenement> evenementCombo = new ComboBox<>(evenements);
        evenementCombo.setPromptText("Sélectionner un événement");

        ComboBox<Participant> participantCombo = new ComboBox<>(participants);
        participantCombo.setPromptText("Sélectionner un participant");

        grid.add(new Label("Événement:"), 0, 0);
        grid.add(evenementCombo, 1, 0);
        grid.add(new Label("Participant:"), 0, 1);
        grid.add(participantCombo, 1, 1);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        Button saveButton = new Button("Enregistrer");
        Button cancelButton = new Button("Annuler");

        saveButton.setOnAction(e -> {
            Evenement selectedEvenement = evenementCombo.getValue();
            Participant selectedParticipant = participantCombo.getValue();

            if (selectedEvenement == null || selectedParticipant == null) {
                showWarning("Veuillez sélectionner un événement et un participant");
                return;
            }

            try {
                // Vérifier si l'événement est complet
                int inscrits = inscriptionDAO.countParticipants(selectedEvenement.getId());
                if (inscrits >= selectedEvenement.getCapaciteMax()) {
                    showWarning("Cet événement est complet");
                    return;
                }

                // Vérifier si le participant est déjà inscrit
                List<Inscription> existing = inscriptionDAO.findByEvenement(selectedEvenement.getId());
                boolean alreadyRegistered = existing.stream()
                        .anyMatch(insc -> insc.getParticipant().getId() == selectedParticipant.getId());

                if (alreadyRegistered) {
                    showWarning("Ce participant est déjà inscrit à cet événement");
                    return;
                }

                Inscription newInscription = new Inscription();
                newInscription.setEvenement(selectedEvenement);
                newInscription.setEvenement(selectedEvenement);
                newInscription.setParticipant(selectedParticipant);
                newInscription.setDateInscription(LocalDate.now());

                inscriptionDAO.create(newInscription);
                showInfo("Inscription ajoutée avec succès");

                loadInscriptions();
                dialog.close();

            } catch (SQLException ex) {
                showError("Erreur lors de l'inscription", ex.getMessage());
            }
        });

        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(saveButton, cancelButton);

        VBox vbox = new VBox(10, grid, buttonBox);

        Scene scene = new Scene(vbox);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void deleteEvenement(Evenement evenement) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer l'événement: " + evenement.getTitre() + " ?");
        alert.setContentText("Cette action supprimera également toutes les inscriptions associées.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // Supprimer d'abord les inscriptions
                inscriptionDAO.delete(evenement.getId());
                // Puis l'événement
                evenementDAO.delete(evenement.getId());

                loadEvenements();
                loadInscriptions();
                showInfo("Événement supprimé avec succès");

            } catch (SQLException ex) {
                showError("Erreur lors de la suppression", ex.getMessage());
            }
        }
    }

    private void deleteParticipant(Participant participant) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer le participant: " + participant.getNom() + " ?");
        alert.setContentText("Cette action supprimera également toutes les inscriptions associées.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // Supprimer d'abord les inscriptions
                inscriptionDAO.delete(participant.getId());
                // Puis le participant
                participantDAO.delete(participant.getId());

                loadParticipants();
                loadInscriptions();
                showInfo("Participant supprimé avec succès");

            } catch (SQLException ex) {
                showError("Erreur lors de la suppression", ex.getMessage());
            }
        }
    }

    private void deleteInscription(Inscription inscription) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer cette inscription ?");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer cette inscription ?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                inscriptionDAO.delete(inscription.getId());
                loadInscriptions();
                showInfo("Inscription supprimée avec succès");

            } catch (SQLException ex) {
                showError("Erreur lors de la suppression", ex.getMessage());
            }
        }
    }

    private void loadData() {
        loadEvenements();
        loadParticipants();
        loadInscriptions();
    }

    private void loadEvenements() {
        try {
            List<Evenement> list = evenementDAO.findAll();
            evenements.setAll(list);
        } catch (SQLException e) {
            showError("Erreur lors du chargement des événements", e.getMessage());
        }
    }

    private void loadParticipants() {
        try {
            List<Participant> list = participantDAO.findAll();
            participants.setAll(list);
        } catch (SQLException e) {
            showError("Erreur lors du chargement des participants", e.getMessage());
        }
    }

    private void loadInscriptions() {
        try {
            List<Inscription> list = inscriptionDAO.findAll();
            inscriptions.setAll(list);
        } catch (SQLException e) {
            showError("Erreur lors du chargement des inscriptions", e.getMessage());
        }
    }

    private void filterParticipants(String searchText) {
        try {
            List<Participant> allParticipants = participantDAO.findAll();
            List<Participant> filtered = allParticipants.stream()
                    .filter(p -> p.getNom().toLowerCase().contains(searchText.toLowerCase())
                    || p.getEmail().toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());
            participants.setAll(filtered);
        } catch (SQLException e) {
            showError("Erreur lors du filtrage", e.getMessage());
        }
    }

    private void filterInscriptions(Evenement evenement, Participant participant) {
        try {
            if (evenement != null && participant != null) {
                List<Inscription> filtered = inscriptionDAO.findByEvenement(evenement.getId())
                        .stream()
                        .filter(i -> i.getParticipant().getId() == participant.getId())
                        .collect(Collectors.toList());
                inscriptions.setAll(filtered);
            } else if (evenement != null) {
                inscriptions.setAll(inscriptionDAO.findByEvenement(evenement.getId()));
            } else if (participant != null) {
                inscriptions.setAll(inscriptionDAO.findByParticipant(participant.getId()));
            } else {
                loadInscriptions();
            }
        } catch (SQLException e) {
            showError("Erreur lors du filtrage", e.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Avertissement");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
