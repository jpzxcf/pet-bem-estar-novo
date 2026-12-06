package br.edu.ifrs.petbemestar.web;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.service.AtendimentoService;

@Controller
public class FaturamentoController {

    private final AtendimentoService atendimentoService;

    public FaturamentoController(AtendimentoService atendimentoService) {
        this.atendimentoService = atendimentoService;
    }

    @GetMapping("/faturamento")
    public String faturamento(@RequestParam(name = "mes", required = false) Integer mesParam,
                              @RequestParam(name = "dia", required = false) Integer diaParam,
                              @RequestParam(name = "ano", required = false) Integer anoParam,
                              Model model) {
        LocalDate hoje = LocalDate.now();
        int ano = (anoParam != null && anoParam >= 2000 && anoParam <= 2100) ? anoParam : hoje.getYear();
        int mes = (mesParam != null && mesParam >= 1 && mesParam <= 12) ? mesParam : hoje.getMonthValue();

        YearMonth yearMonth = YearMonth.of(ano, mes);
        List<Atendimento> realizados;
        BigDecimal total;
        String rotuloPeriodo;

        if (diaParam != null) {
            try {
                LocalDate dataEspecifica = LocalDate.of(ano, mes, diaParam);
                realizados = atendimentoService.listarRealizadosNoDia(dataEspecifica);
                total = atendimentoService.calcularFaturamentoDiario(dataEspecifica);
                rotuloPeriodo = String.format("Total recebido em %02d/%02d/%d (somente realizados)", diaParam, mes, ano);
            } catch (DateTimeException e) {
                model.addAttribute("erro", "Dia inválido para o mês selecionado.");
                realizados = atendimentoService.listarRealizadosNoMes(yearMonth);
                total = atendimentoService.calcularFaturamentoMensal(yearMonth);
                rotuloPeriodo = String.format("Total recebido em %02d/%d (somente realizados)", mes, ano);
                diaParam = null;
            }
        } else {
            realizados = atendimentoService.listarRealizadosNoMes(yearMonth);
            total = atendimentoService.calcularFaturamentoMensal(yearMonth);
            rotuloPeriodo = String.format("Total recebido em %02d/%d (somente realizados)", mes, ano);
        }

        model.addAttribute("mesSelecionado", mes);
        model.addAttribute("diaSelecionado", diaParam);
        model.addAttribute("anoSelecionado", ano);
        model.addAttribute("rotuloPeriodo", rotuloPeriodo);
        model.addAttribute("atendimentos", realizados);
        model.addAttribute("totalFaturamento", total);
        model.addAttribute("quantidadeRealizados", realizados.size());
        return "faturamento";
    }
}
