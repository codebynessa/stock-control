package io.github.codebynessa.stock_control.product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    @Query("""
            select p from Product p
             where lower(p.name) like lower(concat('%', :q, '%'))
                or lower(p.sku) like lower(concat('%', :q, '%'))
            """)
    Page<Product> search(@Param("q") String q, Pageable pageable);

    @Query("""
            select p from Product p
             where p.category.id = :categoryId
               and (lower(p.name) like lower(concat('%', :q, '%'))
                or lower(p.sku) like lower(concat('%', :q, '%')))
            """)
    Page<Product> searchByCategory(@Param("q") String q, @Param("categoryId") Long categoryId, Pageable pageable);

    @Query("select p from Product p where p.active = true and p.balance <= p.minimumStock")
    Page<Product> findLowStock(Pageable pageable);
}