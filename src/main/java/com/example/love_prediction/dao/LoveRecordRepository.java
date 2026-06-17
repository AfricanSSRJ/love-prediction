package com.example.love_prediction.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoveRecordRepository extends JpaRepository<LoveRecord, Long> {
    List<LoveRecord> findByPersonA(String personA);

    // 根据 personA 和 personB 查找记录（可能有多条）
    Optional<LoveRecord> findByPersonAAndPersonB(String personA, String personB);

    // 根据 personA 和 personB 删除所有匹配的记录
    void deleteByPersonAAndPersonB(String personA, String personB);

    /**
     * 查询最受欢迎的 person_b（被喜欢次数最多的对象）
     * @return 包含 person_b 和计数的 Object 数组，例如 ["小明", 10]
     */
    @Query(value = "SELECT person_b, COUNT(*) as cnt FROM love_record GROUP BY person_b ORDER BY cnt DESC LIMIT 1", nativeQuery = true)
    List<Object[]> findMostPopularPerson();

}
