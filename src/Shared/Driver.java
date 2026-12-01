package Shared;
import Client.OllamaClient;
import Model.Model;
import Controller.Controller;
import Strategy.GemmaStrategy;
import Strategy.LLMStrategy;
import Strategy.LlamaStrategy;
import Strategy.QwenStrategy;
import View.View;

import java.util.ArrayList;
import javax.swing.SwingUtilities;

public class Driver {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {


            OllamaClient ollamaClient = new OllamaClient();
            ArrayList<LLMStrategy> strategies = new ArrayList<>();

<<<<<<< HEAD
            // create strategies for the three LLMs
            String modelName1 = "Llama";
            strategies.add(new LlamaStrategy(ollamaClient));

            String modelName2 = "Gemma";
            strategies.add(new GemmaStrategy(ollamaClient));

            String modelName3 = "Qwen";
            strategies.add(new QwenStrategy(ollamaClient));

            // create the view, model and controller
            View view = new View(modelName1, modelName2, modelName3);
            Model model = new Model();
            Controller controller = new Controller(model, view, strategies);
        });
    } //main()
} //Driver
=======
        // create the view, model and controller
        View view = new View(modelName1, modelName2, modelName3);
        Model model = new Model();
        Controller controller = new Controller(model, view, strategies);
    } // main()
} // Driver
>>>>>>> origin/dev
