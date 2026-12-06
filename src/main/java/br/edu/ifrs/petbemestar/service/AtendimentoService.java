package br.edu.ifrs.petbemestar.service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.ifrs.petbemestar.dao.AtendimentoDAO;
import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.StatusAtendimento;
import br.edu.ifrs.petbemestar.dominio.TipoServico;

@Service
public class AtendimentoService {

	private final AtendimentoDAO AtendimentoDAO;

	public AtendimentoService(AtendimentoDAO atendimentoDao) {
		this.AtendimentoDAO = atendimentoDao;
	}

	public List<Atendimento> listarTodos() {
		return AtendimentoDAO.listarTodos();
	}

	public List<Atendimento> buscarPorCliente(String nome) {
		return AtendimentoDAO.buscarPorCliente(nome);
	}

	public void salvar(Atendimento atendimento) {
		if (atendimento.getStatus() == null) {
			atendimento.setStatus(StatusAtendimento.MARCADO);
		}
		validarRegras(atendimento);
		AtendimentoDAO.salvar(atendimento);
	}

	public void atualizar(Atendimento atendimento) {
		if (atendimento.getStatus() == null) {
			atendimento.setStatus(StatusAtendimento.MARCADO);
		}
		validarRegras(atendimento);
		AtendimentoDAO.atualizar(atendimento);
	}

	public void alterarStatus(Long id, StatusAtendimento novoStatus) {
		Atendimento atendimento = AtendimentoDAO.buscarPorId(id);
		if (atendimento == null) {
			throw new RegraDeNegocioException("Atendimento não encontrado.");
		}
		atendimento.setStatus(novoStatus);
		if (novoStatus != StatusAtendimento.DESMARCADO
				&& AtendimentoDAO.existeConflitoHorario(atendimento.getDataAtendimento(), atendimento.getId())) {
			throw new RegraDeNegocioException("Já existe outro atendimento ocupando este dia e horário.");
		}
		AtendimentoDAO.atualizar(atendimento);
	}

	private void validarRegras(Atendimento atendimento) {
		if (atendimento.getTipoServico() == TipoServico.CONSULTA && atendimento.getDataAtendimento() != null) {
			DayOfWeek dia = atendimento.getDataAtendimento().getDayOfWeek();
			boolean diaPermitido = dia == DayOfWeek.TUESDAY
					|| dia == DayOfWeek.THURSDAY
					|| dia == DayOfWeek.SATURDAY;
			if (!diaPermitido) {
				throw new RegraDeNegocioException(
						"Consultas com a Dra. Fernanda só podem ser marcadas às terças, quintas ou sábados.");
			}
		}

		if (atendimento.getStatus() != StatusAtendimento.DESMARCADO && atendimento.getDataAtendimento() != null) {
			if (AtendimentoDAO.existeConflitoHorario(atendimento.getDataAtendimento(), atendimento.getId())) {
				throw new RegraDeNegocioException("Já existe um atendimento marcado para este dia e horário.");
			}
		}
	}
	
	public void remover(Long id) {
		AtendimentoDAO.remover(id);
	}
	
	public List<Atendimento> listarPorCliente(Long clienteId) {
		return AtendimentoDAO.listarPorCliente(clienteId);
	}

	public List<Atendimento> listarPorAnimal(Long animalId) {
		return AtendimentoDAO.listarPorAnimal(animalId);
	}

	public List<Atendimento> listarRealizadosNoMes(YearMonth mes) {
		LocalDateTime inicio = mes.atDay(1).atStartOfDay();
		LocalDateTime fim = mes.plusMonths(1).atDay(1).atStartOfDay();
		return AtendimentoDAO.listarRealizadosNoPeriodo(inicio, fim);
	}

	public BigDecimal calcularFaturamentoMensal(YearMonth mes) {
		LocalDateTime inicio = mes.atDay(1).atStartOfDay();
		LocalDateTime fim = mes.plusMonths(1).atDay(1).atStartOfDay();
		return AtendimentoDAO.calcularFaturamentoNoPeriodo(inicio, fim);
	}

	public List<Atendimento> listarRealizadosNoDia(LocalDate dia) {
		LocalDateTime inicio = dia.atStartOfDay();
		LocalDateTime fim = dia.plusDays(1).atStartOfDay();
		return AtendimentoDAO.listarRealizadosNoPeriodo(inicio, fim);
	}

	public BigDecimal calcularFaturamentoDiario(LocalDate dia) {
		LocalDateTime inicio = dia.atStartOfDay();
		LocalDateTime fim = dia.plusDays(1).atStartOfDay();
		return AtendimentoDAO.calcularFaturamentoNoPeriodo(inicio, fim);
	}

	public List<Atendimento> listarDoDia(LocalDate dia) {
		LocalDateTime inicio = dia.atStartOfDay();
		LocalDateTime fim = dia.plusDays(1).atStartOfDay();
		return AtendimentoDAO.listarNoPeriodo(inicio, fim);
	}
	
	public Atendimento buscarPorId(Long id) {
		return AtendimentoDAO.buscarPorId(id);
	}
	
}
