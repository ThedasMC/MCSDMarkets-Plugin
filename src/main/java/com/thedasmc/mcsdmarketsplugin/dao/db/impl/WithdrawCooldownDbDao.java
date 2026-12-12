package com.thedasmc.mcsdmarketsplugin.dao.db.impl;

import com.thedasmc.mcsdmarketsplugin.MCSDMarkets;
import com.thedasmc.mcsdmarketsplugin.config.SessionFactoryManager;
import com.thedasmc.mcsdmarketsplugin.dao.WithdrawCooldownDao;
import com.thedasmc.mcsdmarketsplugin.model.WithdrawCooldown;
import org.bukkit.Material;
import org.hibernate.Session;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.hibernate.query.MutationQuery;
import org.hibernate.query.Query;

import java.time.ZonedDateTime;
import java.util.UUID;

public class WithdrawCooldownDbDao implements WithdrawCooldownDao {

    private final long cooldownMinutes;
    private final SessionFactoryManager sessionFactoryManager;

    public WithdrawCooldownDbDao(MCSDMarkets plugin, SessionFactoryManager sessionFactoryManager) {
        this.sessionFactoryManager = sessionFactoryManager;
        this.cooldownMinutes = plugin.getConfig().getLong("withdraw-cooldown");
    }

    @Override
    public void insert(WithdrawCooldown withdrawCooldown) {
        try (Session session = sessionFactoryManager.openSession()) {
            Transaction transaction = session.beginTransaction();

            MutationQuery query = session.createMutationQuery("DELETE FROM WithdrawCooldown WHERE id.purchased <= :cutoff");
            query.setParameter("cutoff", ZonedDateTime.now().minusMinutes(cooldownMinutes));
            query.executeUpdate();

            session.persist(withdrawCooldown);
            transaction.commit();
        }
    }

    @Override
    public long getMaterialCountUnderCooldown(UUID uuid, Material material) {
        try (StatelessSession session = sessionFactoryManager.openReadOnlySession()) {
            Query<Long> query = session.createQuery(
                    "SELECT SUM(w.quantity) " +
                                "FROM WithdrawCooldown w " +
                                "WHERE w.id.uuid = :uuid " +
                                "AND w.id.material = :material " +
                                "AND w.id.purchased >= :cutoff", Long.class);

            query.setParameter("uuid", uuid.toString());
            query.setParameter("material", material.name());
            query.setParameter("cutoff", ZonedDateTime.now().minusMinutes(cooldownMinutes));
            query.setMaxResults(1);

            return query.getSingleResult();
        }
    }
}
