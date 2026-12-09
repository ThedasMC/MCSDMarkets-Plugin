package com.thedasmc.mcsdmarketsplugin.dao.file.impl;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.thedasmc.mcsdmarketsplugin.MCSDMarkets;
import com.thedasmc.mcsdmarketsplugin.dao.WithdrawCooldownDao;
import com.thedasmc.mcsdmarketsplugin.dao.file.FileDao;
import com.thedasmc.mcsdmarketsplugin.model.WithdrawCooldown;
import com.thedasmc.mcsdmarketsplugin.model.WithdrawCooldownPK;
import jakarta.validation.ValidatorFactory;
import org.bukkit.Material;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.*;

public class WithdrawCooldownFileDao extends FileDao<UUID> implements WithdrawCooldownDao {

    private final long cooldownMinutes;

    public WithdrawCooldownFileDao(MCSDMarkets plugin, Gson gson, ValidatorFactory validatorFactory) {
        super(gson, validatorFactory, new File(plugin.getDataFolder(), "withdraw-cooldowns"));
        this.cooldownMinutes = plugin.getConfig().getLong("withdraw-cooldown");
    }

    @Override
    public void insert(WithdrawCooldown withdrawCooldown) {
        validate(withdrawCooldown);

        try {
            runWithLock(withdrawCooldown.getId().getUuid(), () -> {
                WithdrawCooldownPK pk = withdrawCooldown.getId();
                List<WithdrawCooldown> cooldowns = getByPlayerId(pk.getUuid());
                boolean exists = cooldowns.stream()
                        .anyMatch(cooldown -> cooldown.getId().equals(withdrawCooldown.getId()));

                if (exists)
                    throw new IllegalArgumentException("Cooldown already exists!");

                cooldowns.add(withdrawCooldown);
                saveFile(pk.getUuid(), cooldowns);
                return withdrawCooldown;
            });
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public int getMaterialCountUnderCooldown(UUID uuid, Material material) {
        try {
            return runWithLock(uuid, () -> {
                ZonedDateTime now = ZonedDateTime.now();
                List<WithdrawCooldown> cooldowns = getByPlayerId(uuid);

                return cooldowns.stream()
                        .filter(cooldown -> cooldown.getId().getMaterial().equals(material.name()))
                        .filter(cooldown -> cooldown.getId().getPurchased().plusMinutes(cooldownMinutes).isAfter(now))
                        .mapToInt(WithdrawCooldown::getQuantity)
                        .sum();
            });
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private List<WithdrawCooldown> getByPlayerId(UUID uuid) {
        File file = new File(savesDir, uuid + ".json");

        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            //noinspection UnstableApiUsage
            return gson.fromJson(reader, new TypeToken<List<WithdrawCooldown>>(){}.getType());
        } catch (FileNotFoundException e) {
            return new ArrayList<>();
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private void saveFile(UUID uuid, List<WithdrawCooldown> cooldowns) throws IOException {
        File file = new File(savesDir, uuid + ".json");

        if (cooldowns.isEmpty() && file.exists() && file.delete())
            return;

        ZonedDateTime now = ZonedDateTime.now();

        String json = gson.toJson(
                cooldowns.stream()//Only include non-expired cooldowns
                    .filter(cooldown -> cooldown.getId().getPurchased().plusMinutes(cooldownMinutes).isAfter(now))
                    .toList()
        );
        saveContent(json, file);
    }
}
