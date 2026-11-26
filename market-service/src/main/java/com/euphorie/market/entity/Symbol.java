package com.euphorie.market.entity;


import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="Symbols")
@Getter 
@Setter 
@Builder 
@NoArgsConstructor // for jpa
@AllArgsConstructor
public class Symbol {
    
    @Id
    String symbolName;
    @Column(nullable=false)
    String name;

    @OneToMany(mappedBy = "symbol")
    private List<Subscription> subscriptions; 

}
