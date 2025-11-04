package com.manager.customer.clienteejb;

import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.lang.management.ManagementFactory;
import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.util.HashMap;
import java.util.Map;

/**
 * Recurso REST para monitorar estatísticas do pool de EJBs
 * 
 * Este endpoint permite verificar o uso do pool de EJBs em tempo de execução.
 * Útil para diagnóstico e monitoramento de performance.
 * 
 * Nota: Funciona melhor em servidores como WildFly que expõem MBeans para EJBs
 */
@Path("/pool-monitor")
@Produces(MediaType.APPLICATION_JSON)
public class PoolMonitorResource {
    
    @EJB
    private ClienteEjb clienteEjb;
    
    /**
     * Retorna informações sobre o pool de EJBs
     * GET /api/pool-monitor
     */
    @GET
    public Response getPoolInfo() {
        try {
            Map<String, Object> info = new HashMap<>();
            
            // Informações básicas do EJB
            info.put("ejbName", "ClienteEjbImpl");
            info.put("ejbType", "Stateless");
            info.put("status", "Ativo - Pool gerenciado pelo container");
            
            // Tentar obter estatísticas via JMX (se disponível)
            try {
                MBeanServer mbs = ManagementFactory.getPlatformMBeanServer();
                
                // Caminho do MBean pode variar conforme o servidor
                // WildFly: jboss.as:subsystem=ejb3,*
                // Payara/GlassFish: amx:type=ejb-pool-monitor,*
                
                Map<String, Object> jmxStats = getJMXStats(mbs);
                if (!jmxStats.isEmpty()) {
                    info.put("jmxStats", jmxStats);
                }
            } catch (Exception e) {
                info.put("jmxStats", "Não disponível: " + e.getMessage());
            }
            
            // Informações sobre o comportamento do pool
            info.put("poolBehavior", Map.of(
                "instancesAreReused", true,
                "stateless", true,
                "threadSafe", true,
                "managedByContainer", true
            ));
            
            // Informações sobre transações
            info.put("transactionManagement", Map.of(
                "type", "JTA",
                "managedByContainer", true,
                "defaultAttribute", "REQUIRED"
            ));
            
            // Teste de disponibilidade do EJB
            try {
                clienteEjb.listarTodosClientes();
                info.put("ejbAvailable", true);
                info.put("ejbTestMessage", "EJB respondeu com sucesso");
            } catch (Exception e) {
                info.put("ejbAvailable", false);
                info.put("ejbTestMessage", "Erro ao testar EJB: " + e.getMessage());
            }
            
            return Response.ok(info).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Erro ao obter informações do pool: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Tenta obter estatísticas do pool via JMX
     */
    private Map<String, Object> getJMXStats(MBeanServer mbs) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // Tentar encontrar MBeans relacionados a EJBs
            // WildFly usa diferentes caminhos
            ObjectName pattern = new ObjectName("jboss.as:subsystem=ejb3,*");
            
            var mbeans = mbs.queryNames(pattern, null);
            if (!mbeans.isEmpty()) {
                stats.put("mbeansFound", mbeans.size());
                stats.put("mbeanNames", mbeans.stream()
                    .map(ObjectName::toString)
                    .toList());
            } else {
                stats.put("message", "Nenhum MBean de EJB encontrado (pode variar conforme o servidor)");
            }
        } catch (Exception e) {
            stats.put("error", "Erro ao acessar JMX: " + e.getMessage());
        }
        
        return stats;
    }
    
    /**
     * Informações gerais sobre como funciona o pooling
     * GET /api/pool-monitor/info
     */
    @GET
    @Path("/info")
    public Response getPoolingInfo() {
        Map<String, Object> info = Map.of(
            "title", "Como Funciona o Pool de EJBs",
            "description", "O ClienteEjbImpl está configurado como @Stateless, o que significa que o container gerencia automaticamente um pool de instâncias",
            "benefits", new String[]{
                "Instâncias são reutilizadas entre requisições",
                "Suporta múltiplas requisições simultâneas",
                "Controle eficiente de recursos (memória, threads)",
                "Gerenciamento automático pelo container"
            },
            "configuration", Map.of(
                "file", "src/main/webapp/WEB-INF/jboss-ejb3.xml",
                "description", "Arquivo de configuração do pool (WildFly)",
                "defaultPoolSize", "Configurado pelo servidor (geralmente 20-50)"
            ),
            "monitoring", Map.of(
                "wildflyConsole", "http://localhost:9990/console",
                "jmx", "Via MBeans expostos pelo servidor",
                "endpoint", "/api/pool-monitor"
            )
        );
        
        return Response.ok(info).build();
    }
}

