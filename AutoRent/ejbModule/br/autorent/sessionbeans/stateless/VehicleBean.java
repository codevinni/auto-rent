package br.autorent.sessionbeans.stateless;

import java.util.List;

import br.autorent.enums.VehicleCategory;
import br.autorent.enums.VehicleStatus;
import br.autorent.messaging.NotificationProducerBean;
import br.autorent.model.Agency;
import br.autorent.model.Vehicle;
import br.autorent.sessionbeans.interfaces.IAvailabilityInterest;
import br.autorent.sessionbeans.interfaces.IVehicle;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.TypedQuery;

/**
 * EJB Stateless que implementa operações CRUD e consultas para a entidade {@link Vehicle}.
 */
@Stateless
public class VehicleBean extends AbstractCrudBean<Vehicle> implements IVehicle {

	@EJB
	private IAvailabilityInterest interestBean;

	@EJB
	private NotificationProducerBean notificationProducer;

	/** Inicializa o bean com a classe {@link Vehicle}. */
	public VehicleBean() {
		super(Vehicle.class);
	}

	/**
	 * {@inheritDoc}
	 * Caso o novo veículo seja criado como {@code AVAILABLE} e não existissem outros da mesma categoria na agência,
	 * publica notificação assíncrona se houver interessados.
	 */
	@Override
	public Vehicle create(Vehicle vehicle) {
		
		boolean notify = false;
		
		if (vehicle.getStatus() == VehicleStatus.AVAILABLE && vehicle.getAgency() != null && vehicle.getCategory() != null) {
			
			long otherAvailable = countAvailableByAgencyAndCategory(vehicle.getAgency().getId(), vehicle.getCategory(), null);
			
			if (otherAvailable == 0 && interestBean.hasInterest(vehicle.getAgency().getId(), vehicle.getCategory()))
				notify = true;
		}

		Vehicle created = super.create(vehicle);
		
		if (notify) 
			notificationProducer.sendVehicleAvailable(created);
		
		return created;
	}

	/**
	 * {@inheritDoc}
	 * Caso o veículo passe para {@code AVAILABLE} e antes não houvesse nenhum disponível da mesma categoria na agência,
	 * publica notificação assíncrona se houver interessados.
	 */
	@Override
	public Vehicle update(Vehicle vehicle) {
		
		Vehicle current = (vehicle.getId() != null) ? searchByPrimaryKey(vehicle.getId()) : null;
		VehicleStatus previousStatus = (current != null) ? current.getStatus() : null;

		boolean notify = false;
		
		if (vehicle.getStatus() == VehicleStatus.AVAILABLE && previousStatus != VehicleStatus.AVAILABLE
				&& vehicle.getAgency() != null && vehicle.getCategory() != null) {
			
			long otherAvailable = countAvailableByAgencyAndCategory(vehicle.getAgency().getId(), vehicle.getCategory(), vehicle.getId());
			
			if (otherAvailable == 0 && interestBean.hasInterest(vehicle.getAgency().getId(), vehicle.getCategory())) 
				notify = true;
			
		}

		Vehicle updated = super.update(vehicle);
		
		if (notify) 
			notificationProducer.sendVehicleAvailable(updated);
		
		return updated;
	}

	private long countAvailableByAgencyAndCategory(Long agencyId, VehicleCategory category, Long excludeVehicleId) {
		
		String jpql = "SELECT COUNT(v) FROM Vehicle v WHERE v.agency.id = :agencyId AND v.category = :category AND v.status = :status";
		
		if (excludeVehicleId != null) 
			jpql += " AND v.id <> :excludeId";
		
		TypedQuery<Long> query = getEntityManager().createQuery(jpql, Long.class)
				.setParameter("agencyId", agencyId)
				.setParameter("category", category)
				.setParameter("status", VehicleStatus.AVAILABLE);

		if (excludeVehicleId != null) 
			query.setParameter("excludeId", excludeVehicleId);

		Long count = query.getSingleResult();
		
		return count != null ? count : 0L;
	}

	/** {@inheritDoc} */
	@Override
	public List<Vehicle> findAvailableByAgency(Long agencyId) {
		
		String jpql = "SELECT v FROM Vehicle v WHERE v.agency.id = :agencyId AND v.status = :status";
		TypedQuery<Vehicle> query = getEntityManager().createQuery(jpql, Vehicle.class);
		
		return query.setParameter("agencyId", agencyId)
					.setParameter("status", VehicleStatus.AVAILABLE)
					.getResultList();
	}

	/** {@inheritDoc} */
	@Override
	public List<Vehicle> findRentedVehicles() {
		
		String jpql = "SELECT v FROM Vehicle v WHERE v.status = :status";
		TypedQuery<Vehicle> query = getEntityManager().createQuery(jpql, Vehicle.class);
		
		return query.setParameter("status", VehicleStatus.RENTED)
					.getResultList();
	}

	/**
	 * {@inheritDoc}
	 * Constrói a query JPQL dinamicamente conforme os filtros não-nulos.
	 */
	@Override
	public List<Vehicle> findByFilter(VehicleCategory category, Long agencyId, VehicleStatus status) {

		StringBuilder jpql = new StringBuilder("SELECT v FROM Vehicle v WHERE 1=1");

		if (category != null) 
			jpql.append(" AND v.category = :category");
		
		if (agencyId != null) 
			jpql.append(" AND v.agency.id = :agencyId");
		
		if (status != null)
			jpql.append(" AND v.status = :status");
		
		TypedQuery<Vehicle> query = getEntityManager().createQuery(jpql.toString(), Vehicle.class);
		
		if (category != null) 
			query.setParameter("category", category);
		
		if (agencyId != null) 
			query.setParameter("agencyId", agencyId);
		
		if (status != null)
			query.setParameter("status", status);
		
		return query.getResultList();
	}

	/** {@inheritDoc} */
	@Override
	public List<Agency> findAgenciesWithAvailableVehiclesByCategory(VehicleCategory category) {

		String jpql = "SELECT DISTINCT v.agency FROM Vehicle v WHERE v.category = :category AND v.status = :status";
		TypedQuery<Agency> query = getEntityManager().createQuery(jpql, Agency.class);
		
		return query.setParameter("category", category)
					.setParameter("status", VehicleStatus.AVAILABLE)
	                .getResultList();
	}

}
