package com.thedasmc.mcsdmarketsplugin.dao;

import com.thedasmc.mcsdmarketsplugin.model.WithdrawCooldown;
import org.bukkit.Material;

import java.util.UUID;

public interface WithdrawCooldownDao {

    void insert(WithdrawCooldown withdrawCooldown);

    long getMaterialCountUnderCooldown(UUID uuid, Material material);

}
