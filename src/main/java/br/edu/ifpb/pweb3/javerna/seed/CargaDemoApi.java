package br.edu.ifpb.pweb3.javerna.seed;

import jakarta.persistence.EntityManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
public class CargaDemoApi implements CommandLineRunner {
    private final EntityManager em;
    public CargaDemoApi(EntityManager em) { this.em = em; }

    @Override
    @Transactional
    public void run(String... args) { CargaInicial.povoar(em); }
}
