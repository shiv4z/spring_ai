package com.chat.bot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.chat.bot.entity.Plan;
import com.chat.bot.entity.PlanId;

@Repository
public interface PlanRepository extends JpaRepository<Plan, PlanId> {

    @Query("SELECT COUNT(DISTINCT p.planCode) FROM Plan p WHERE p.isActive = true")
    long countActivePlans();

    @Query("SELECT COUNT(DISTINCT p.planCode) FROM Plan p")
    long countAllPlans();

    @Query("SELECT COUNT(DISTINCT p.planCode) FROM Plan p WHERE p.finYear = :finYear")
    long countPlansByFinYear(@Param("finYear") String finYear);

    @Query("SELECT COUNT(DISTINCT p.planCode) FROM Plan p WHERE p.stateCode = :stateCode")
    long countPlansByState(@Param("stateCode") Integer stateCode);

    @Query("SELECT COUNT(DISTINCT p.planCode) FROM Plan p WHERE p.localBodyCode = :localBodyCode")
    long countPlansByLocalBody(@Param("localBodyCode") Integer localBodyCode);
}
