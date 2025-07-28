package com.minsait.onesait.notification.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.minsait.onesait.notification.model.Communication;

import jakarta.transaction.Transactional;

public interface CommunicationRepository extends JpaRepository<Communication, String> {

	Communication findByTypeIgnoreCase(String type);

	@Modifying
	@Transactional
	@Query("delete from Communication c where c.type= :communicationType")
	void deleteByType(@Param("communicationType") String communicationType);

}
