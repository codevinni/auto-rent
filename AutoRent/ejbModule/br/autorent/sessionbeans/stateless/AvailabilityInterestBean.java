package br.autorent.sessionbeans.stateless;

import java.util.List;

import br.autorent.enums.VehicleCategory;
import br.autorent.model.AvailabilityInterest;
import br.autorent.sessionbeans.interfaces.IAvailabilityInterest;
import jakarta.ejb.Stateless;
import jakarta.persistence.TypedQuery;

/**
 * EJB Stateless para cadastro e consulta de interesses por disponibilidade de veículos.
 */
@Stateless
public class AvailabilityInterestBean extends AbstractCrudBean<AvailabilityInterest> implements IAvailabilityInterest {

	/** Inicializa o bean com a classe {@link AvailabilityInterest}. */
	public AvailabilityInterestBean() {
		super(AvailabilityInterest.class);
	}

	/** {@inheritDoc} */
	@Override
	public boolean hasInterest(Long agencyId, VehicleCategory category) {
		
		if (agencyId == null || category == null) 
			return false;
	
		String jpql = "SELECT COUNT(a) FROM AvailabilityInterest a WHERE a.agencyId = :agencyId AND a.category = :category";
		Long count = getEntityManager().createQuery(jpql, Long.class)
				.setParameter("agencyId", agencyId)
				.setParameter("category", category)
				.getSingleResult();
		
		return count != null && count > 0;
	}

	/** {@inheritDoc} */
	@Override
	public List<AvailabilityInterest> findByAgencyAndCategory(Long agencyId, VehicleCategory category) {
		
		String jpql = "SELECT a FROM AvailabilityInterest a WHERE a.agencyId = :agencyId AND a.category = :category";
		TypedQuery<AvailabilityInterest> query = getEntityManager().createQuery(jpql, AvailabilityInterest.class);
		
		return query.setParameter("agencyId", agencyId).setParameter("category", category).getResultList();
	}

	/** {@inheritDoc} */
	@Override
	public boolean existsForUser(Long userId, Long agencyId, VehicleCategory category) {
		
		if (userId == null || agencyId == null || category == null) 
			return false;
		
		String jpql = "SELECT COUNT(a) FROM AvailabilityInterest a WHERE a.userId = :userId AND a.agencyId = :agencyId AND a.category = :category";
		Long count = getEntityManager().createQuery(jpql, Long.class)
				.setParameter("userId", userId).setParameter("agencyId", agencyId)
				.setParameter("category", category).getSingleResult();
		
		return count != null && count > 0;
	}
}