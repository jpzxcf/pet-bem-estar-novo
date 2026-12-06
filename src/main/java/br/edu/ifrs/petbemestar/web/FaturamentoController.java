package br.edu.ifrs.petbemestar.web;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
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
    public String faturamento(@RequestParam(name = "mes", required = false) String mesParam, Model model) {
        YearMonth mes = YearMonth.now();
        if (mesParam != null && !mesParam.isBlank()) {
            try {
                mes = YearMonth.parse(mesParam);
            } catch (DateTimeParseException ignored) {
                mes = YearMonth.now();
            }
        }

        List<Atendimento> realizados = atendimentoService.listarRealizadosNoMes(mes);
        BigDecimal total = atendimentoService.calcularFaturamentoMensal(mes);

        model.addAttribute("mesSelecionado", mes.toString());
        model.addAttribute("atendimentos", realizados);
        model.addAttribute("totalFaturamento", total);
        model.addAttribute("quantidadeRealizados", realizados.size());
        return "faturamento";
    }
}
