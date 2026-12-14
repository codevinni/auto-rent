package br.autorent.messaging;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import br.autorent.model.Rental;
import br.autorent.model.Vehicle;
import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSDestinationDefinition;
import jakarta.jms.MapMessage;
import jakarta.jms.Queue;

/**
 * EJB Stateless produtor de mensagens JMS para notificações assíncronas.
 * Publica eventos de disponibilidade de veículos e atraso na devolução sem impactar o fluxo principal.
 */
@JMSDestinationDefinition(
		name = "java:/jms/queue/AutoRentNotifications",
		interfaceName = "jakarta.jms.Queue",
		destinationName = "AutoRentNotifications"
)
@Stateless
public class NotificationProducerBean {

	@Inject
	private JMSContext jmsContext;

	@Resource(lookup = "java:/jms/queue/AutoRentNotifications")
	private Queue queue;

	/**
	 * Publica uma mensagem assíncrona informando que um veículo ficou disponível.
	 *
	 * @param vehicle veículo que passou para o status {@code AVAILABLE}
	 */
	public void sendVehicleAvailable(Vehicle vehicle) {
		
		try {
			
			MapMessage message = jmsContext.createMapMessage();
			
			message.setString("tipoEvento", "VEICULO_DISPONIVEL");
			message.setLong("veiculoId", vehicle.getId());
			message.setString("placa", vehicle.getLicensePlate());
			message.setString("marca", vehicle.getBrand());
			message.setString("modelo", vehicle.getModel());
			message.setString("categoria", vehicle.getCategory().name());
			message.setLong("agenciaId", vehicle.getAgency().getId());
			message.setString("agenciaNome", vehicle.getAgency().getName());
			message.setString("dataHora", LocalDateTime.now().toString());

			jmsContext.createProducer().send(queue, message);
			
		} catch (Exception e) {
			System.err.println("[JMS] Erro ao publicar evento VEICULO_DISPONIVEL: " + e.getMessage());
		}
	}

	/**
	 * Publica uma mensagem assíncrona informando atraso na devolução de uma locação.
	 *
	 * @param rental locação identificada em atraso
	 */
	public void sendRentalOverdue(Rental rental) {
		
		try {
			
			long overdueDays = ChronoUnit.DAYS.between(rental.getExpectedReturnDate(), java.time.LocalDate.now());
			
			if (overdueDays < 1) 
				overdueDays = 1;
			
			MapMessage message = jmsContext.createMapMessage();
			
			message.setString("tipoEvento", "LOCACAO_EM_ATRASO");
			message.setLong("usuarioId", rental.getUser().getId());
			message.setLong("locacaoId", rental.getId());
			message.setLong("veiculoId", rental.getVehicle().getId());
			message.setString("placa", rental.getVehicle().getLicensePlate());
			message.setString("dataPrevDevolucao", rental.getExpectedReturnDate().toString());
			message.setLong("diasEmAtraso", overdueDays);

			jmsContext.createProducer().send(queue, message);
			
		} catch (Exception e) {
			System.err.println("[JMS] Erro ao publicar evento LOCACAO_EM_ATRASO: " + e.getMessage());
		}
	}
}