// modules/product/entity/SolutionProduct.java
package com.example.admin.modules.product.entity;

import lombok.Data;
import javax.persistence.*;

@Data
@Entity @Table(name="solution_products", uniqueConstraints=@UniqueConstraint(name="unique_solution_product", columnNames={"solution_id","product_id"}))
public class SolutionProduct {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @Column(nullable=false) private Integer solution_id;
    @Column(nullable=false) private Integer product_id;
    @Column(columnDefinition="TEXT") private String description;
    private Integer sort_order=0;
}