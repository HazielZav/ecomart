package com.hazzav.ecomart.controller;

import com.knuddels.jtokkit.Encodings;
import com.knuddels.jtokkit.api.ModelType;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/categorizador")
class CategorizadorDeProductosController {

    private final ChatClient chatClient;

    public CategorizadorDeProductosController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultOptions(ChatOptions
                        .builder()
                        .model("gpt-4o-mini")
                        .build())
                .build();
    }

    @GetMapping
    public String categorizarProductos(String producto) {
        var system = """
                Actua cmo un categorizador de productos y debes responder solo con el nombre de la categoria del producto informado
                
                Escoge una categoria de la siguiente lista:
                
                1. Higiene Personal
                2. Electrónicos
                3. Deportes
                4. Otros
                
                Ejemplo de uso:
                
                Producto: Pelota de fútbol
                Respuesta: Deportes
                """;
        var tokens = contadorDeTokens(system, producto);
        System.out.println(tokens);
        return this.chatClient.prompt()
                .system(system)
                .user(producto)
                .options(ChatOptions.builder()
                        .temperature(0.80).build())
                .advisors(new SimpleLoggerAdvisor())
                .call()
                .content();
    }

    private int contadorDeTokens(String system, String user){
        var registry = Encodings.newDefaultEncodingRegistry();
        var enc = registry.getEncodingForModel(ModelType.GPT_4O_MINI);

        return enc.countTokens(system + user);
    }
}
