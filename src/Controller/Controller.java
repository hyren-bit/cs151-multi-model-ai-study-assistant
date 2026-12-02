package Controller;

import Model.LLMResponse;
import Model.Model;
import Strategy.LLMStrategy;
import View.View;

import java.util.ArrayList;
import javax.swing.SwingUtilities;

public class Controller {
    private final Model model;
    private final View view;
    private final ArrayList<LLMStrategy> strategies;
    private long currentRequestId = 0;

    public Controller(Model model, View view, ArrayList<LLMStrategy> strategies) {
        this.model = model;
        this.view = view;
        this.strategies = strategies;

        if (this.view != null) {
            this.view.attachModel(this.model);
            this.model.addObservers(this.view.getModelObservers());

            this.view.attachUserPromptListener(e -> {
                handleAskModels();
            });
        }
    }

    public void handleAskModels() {
        String question = "";
        if (view != null) {
            question = view.getUserPrompt();
        }

        if (question == null || question.trim().isEmpty()) {
            return;
        }

        long requestId = ++currentRequestId;
        ArrayList<String> modelNames = new ArrayList<String>();
        for (int i = 0; i < strategies.size(); i++) {
            modelNames.add(strategies.get(i).getDisplayName());
        }

        model.startNew(question, modelNames);

        for (int i = 0; i < strategies.size(); i++) {
            LLMStrategy strategy = strategies.get(i);
            String displayName = strategy.getDisplayName();

            strategy.generate(question).thenAccept(response -> {
                if (response != null) {
                    SwingUtilities.invokeLater(() -> {
                        if (requestId == currentRequestId) {
                            model.updateResponse(displayName, response);
                        }
                    });
                }
            });
        }
    }
}