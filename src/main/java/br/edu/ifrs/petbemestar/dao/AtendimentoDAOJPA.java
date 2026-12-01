package br.edu.ifrs.petbemestar.dao;

import java.util.List;

import org.springframework.stereotype.Repository;

import br.edu.ifrs.petbemestar.dominio.Animal;
import br.edu.ifrs.petbemestar.dominio.Atendimento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Repository
@Transactional
public class AtendimentoDAOJPA implements AtendimentoDAO {

	@PersistenceContext
    private EntityManager em;
	
	 @Override
	    public List<Atendimento> listarTodos() {
	        return em.createQuery("SELECT a FROM Atendimento a", Atendimento.class)
	                .getResultList();
	 }
	
	 @Override
	 public List<Atendimento> buscarPorCliente(String nome) {
	     String filtro = (nome == null) ? "" : nome.trim().toLowerCase();
	     return em.createQuery(
	             "SELECT a FROM Atendimento a WHERE LOWER(a.nomeCliente.nome) LIKE :nome ORDER BY a.dataAtendimento",
	             Atendimento.class)
	             .setParameter("nome", "%" + filtro + "%")
	             .getResultList();
	 }

	    @Override
	    public void salvar(Atendimento atendimento) {
	        em.persist(atendimento);
	    }

	    @Override
	    public void atualizar(Atendimento atendimento) {
	        em.merge(atendimento);
	    }

	    @Override
	    public void remover(Long id) {
	        Atendimento atendimento = em.find(Atendimento.class, id);
	        if (atendimento != null) {
	            em.remove(atendimento);
	        }
	    }

	    @Override
	    public List<Atendimento> listarPorCliente(Long clienteId) {
	        return em.createQuery(
	                "SELECT a FROM Atendimento a WHERE a.nomeCliente.id = :clienteId ORDER BY a.dataAtendimento",
	                Atendimento.class)
	                .setParameter("clienteId", clienteId)
	                .getResultList();
	    }

	    @Override
	    public Atendimento buscarPorId(Long id) {
	        return em.find(Atendimento.class, id);
	    }











}
