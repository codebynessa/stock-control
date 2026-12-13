package io.github.codebynessa.stock_control.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Modifying
    @Query("""
            update Product p
               set p.balance = p.balance - :quantity
             where p.id = :id and p.active = true and p.balance >= :quantity
            """)
    int decreaseBalance(@Param("id") Long id, @Param("quantity") int quantity);

    @Modifying
    @Query("""
            update Product p
               set p.balance = p.balance + :quantity
             where p.id = :id and p.active = true
            """)
    int increaseBalance(@Param("id") Long id, @Param("quantity") int quantity);
}