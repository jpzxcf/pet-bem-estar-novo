package br.edu.ifrs.petbemestar.dao;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.StatusAtendimento;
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
	    public List<Atendimento> listarPorAnimal(Long animalId) {
	        return em.createQuery(
	                "SELECT a FROM Atendimento a WHERE a.animalAtendido.id = :animalId ORDER BY a.dataAtendimento DESC",
	                Atendimento.class)
	                .setParameter("animalId", animalId)
	                .getResultList();
	    }

	    @Override
	    public Atendimento buscarPorId(Long id) {
	        return em.find(Atendimento.class, id);
	    }

	    @Override
	    public boolean existeConflitoHorario(LocalDateTime dataAtendimento, Long ignorarId) {
	        Long total = em.createQuery(
	                "SELECT COUNT(a) FROM Atendimento a " +
	                "WHERE a.dataAtendimento = :data " +
	                "AND a.status <> :desmarcado " +
	                "AND (:ignorarId IS NULL OR a.id <> :ignorarId)",
	                Long.class)
	                .setParameter("data", dataAtendimento)
	                .setParameter("desmarcado", StatusAtendimento.DESMARCADO)
	                .setParameter("ignorarId", ignorarId)
	                .getSingleResult();
	        return total != null && total > 0;
	    }
}
