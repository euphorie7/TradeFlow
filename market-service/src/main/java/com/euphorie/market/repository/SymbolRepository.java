package com.euphorie.market.repository;


import com.euphorie.market.entity.Symbol;
import com.euphorie.market.entity.Subscription;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SymbolRepository  extends JpaRepository<Symbol, String>{


}
