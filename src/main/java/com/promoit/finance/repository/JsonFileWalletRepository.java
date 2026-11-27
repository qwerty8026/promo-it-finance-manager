package com.promoit.finance.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.promoit.finance.model.Wallet;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

/**
 * Реализация WalletRepository, которая сохраняет кошельки в JSON-файлы.
 */
public class JsonFileWalletRepository implements WalletRepository {

    private final ObjectMapper mapper;
    private final String dataDirectory = "data"; // Папка для хранения файлов

    public JsonFileWalletRepository() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule()); // Поддержка LocalDateTime
        mapper.enable(SerializationFeature.INDENT_OUTPUT); // Красивое форматирование JSON

        new File(dataDirectory).mkdirs();
    }

    @Override
    public void save(Wallet wallet) {
        try {
            String filePath = dataDirectory + "/" + wallet.getOwnerLogin() + "_wallet.json";
            mapper.writeValue(new File(filePath), wallet);
            System.out.println(" Кошелёк пользователя " + wallet.getOwnerLogin() + " сохранен.");
        } catch (IOException e) {
            System.err.println(" Ошибка при сохранении кошелька: " + e.getMessage());
        }
    }

    @Override
    public Optional<Wallet> load(String ownerLogin) {
        String filePath = dataDirectory + "/" + ownerLogin + "_wallet.json";
        File file = new File(filePath);

        if (!file.exists()) {
            return Optional.empty();
        }

        try {
            Wallet wallet = mapper.readValue(file, Wallet.class);
            return Optional.of(wallet);
        } catch (IOException e) {
            System.err.println(" Ошибка при чтении кошелька: " + e.getMessage());
            return Optional.empty();
        }
    }
}