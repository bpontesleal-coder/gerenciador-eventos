# Resumo da execução real dos testes e da cobertura

Gerado em 04/12/2026 20:02 a partir de `mvn clean verify` (Scripts/testes.sh).

| Classe de teste | Testes | Falhas | Erros | Ignorados | Tempo (s) |
|---|---|---|---|---|---|
| blackbox.CaixaPretaTest | 63 | 0 | 0 | 0 | 6.581 |
| e2e.InterfaceGraficaE2ETest | 6 | 0 | 0 | 0 | 9.218 |
| e2e.RoteiroProfessorE2ETest | 1 | 0 | 0 | 0 | 0.405 |
| integration.ExportacaoIntegrationTest | 5 | 0 | 0 | 0 | 0.376 |
| integration.RepositoriosIntegrationTest | 6 | 0 | 0 | 0 | 0.113 |
| integration.ServicosIntegrationTest | 7 | 0 | 0 | 0 | 0.65 |
| seguranca.AuditoriaSegurancaTest | 9 | 0 | 0 | 0 | 0.749 |
| unit.ArquiteturaTest | 5 | 0 | 0 | 0 | 0.026 |
| unit.EventoServiceTest | 7 | 0 | 0 | 0 | 1.317 |
| unit.MidiaServiceTest | 6 | 0 | 0 | 0 | 0.071 |
| unit.PasswordHasherTest | 3 | 0 | 0 | 0 | 0.308 |
| unit.UsuarioServiceTest | 8 | 0 | 0 | 0 | 0.127 |
| unit.ValidacoesTest | 5 | 0 | 0 | 0 | 0.009 |
| **Total** | **131** | **0** | **0** | **0** | |

## Cobertura JaCoCo por pacote

| Pacote | Linhas | Ramos (branches) |
|---|---|---|
| br.edu.prj.eventos | 6.7% (2/30) | 0.0% (0/0) |
| br.edu.prj.eventos.controllers | 76.6% (72/94) | 56.2% (9/16) |
| br.edu.prj.eventos.dto | 95.2% (20/21) | 50.0% (2/4) |
| br.edu.prj.eventos.entities | 94.8% (109/115) | 50.0% (1/2) |
| br.edu.prj.eventos.infra | 83.5% (106/127) | 66.7% (24/36) |
| br.edu.prj.eventos.repositories | 84.8% (335/395) | 81.1% (73/90) |
| br.edu.prj.eventos.services | 91.3% (418/458) | 72.7% (186/256) |
| br.edu.prj.eventos.views | 66.1% (825/1249) | 32.9% (82/249) |
| **Total** | **75.8% (1887/2489)** | **57.7% (377/653)** |

## Classes com menor cobertura de linhas

| Classe | Linhas cobertas |
|---|---|
| views.ImagemDialog | 0.0% (0/10) |
| views.ReprodutorVideo | 0.0% (0/21) |
| views.MensagensSwing | 0.0% (0/15) |
| views.DetalhesEventoDialog | 0.0% (0/44) |
| views.SplashScreenView | 0.0% (0/22) |
| views.SobreDialog | 0.0% (0/22) |
| eventos.App | 6.7% (2/30) |
| views.GaleriaMidiasPanel.new DefaultListCellRenderer() {...} | 10.0% (1/10) |
| views.GaleriaMidiasPanel.new DefaultListCellRenderer() {...} | 16.7% (1/6) |
| views.GaleriaMidiasPanel.new MouseAdapter() {...} | 25.0% (1/4) |
| views.EventosCompartilhadosPanel.new MouseAdapter() {...} | 25.0% (1/4) |
| views.MeusEventosPanel.new MouseAdapter() {...} | 25.0% (1/4) |
