package com.example.asset.repository;

import com.example.asset.model.CidConfig;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * CID 설정 Repository
 * CidConfig 엔티티에 대한 데이터베이스 접근을 제공
 */
public interface CidConfigRepository extends JpaRepository<CidConfig, Long> {
}
