package autorent.AutoRentGraphQL.service;

import java.util.Properties;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import br.autorent.sessionbeans.interfaces.IAgency;
import br.autorent.sessionbeans.interfaces.IFleetStatus;
import br.autorent.sessionbeans.interfaces.IRental;
import br.autorent.sessionbeans.interfaces.IVehicle;

/**
 * Serviço de localização dos EJBs remotos no WildFly via JNDI.
 * Fornece referências aos beans Stateless e Singleton consumidos pela API GraphQL.
 */
public class EjbService {

	private static InitialContext context;

	private static IVehicle vehicleBean;
	private static IAgency agencyBean;
	private static IRental rentalBean;
	private static IFleetStatus fleetStatusBean;

	/**
	 * Obtém ou inicializa o contexto JNDI conectado ao WildFly.
	 *
	 * @return contexto inicial JNDI
	 * @throws NamingException se ocorrer erro na criação do contexto
	 */
	private static InitialContext getContext() throws NamingException {
		
		if (context == null) {
			Properties props = new Properties();
			props.put(Context.INITIAL_CONTEXT_FACTORY, "org.wildfly.naming.client.WildFlyInitialContextFactory");
			props.put(Context.PROVIDER_URL, "http-remoting://localhost:8080");
			context = new InitialContext(props);
		}
		
		return context;
	}

	/**
	 * Retorna o bean remoto de veículos.
	 *
	 * @return instância de {@link IVehicle}
	 * @throws NamingException se ocorrer erro no lookup JNDI
	 */
	public static synchronized IVehicle getVehicleBean() throws NamingException {
		
		if (vehicleBean == null) 
			vehicleBean = (IVehicle) getContext().lookup("ejb:AutoRentEAR/AutoRent/VehicleBean!br.autorent.sessionbeans.interfaces.IVehicle");
		
		return vehicleBean;
	}

	/**
	 * Retorna o bean remoto de agências.
	 *
	 * @return instância de {@link IAgency}
	 * @throws NamingException se ocorrer erro no lookup JNDI
	 */
	public static synchronized IAgency getAgencyBean() throws NamingException {
		
		if (agencyBean == null)
			agencyBean = (IAgency) getContext().lookup("ejb:AutoRentEAR/AutoRent/AgencyBean!br.autorent.sessionbeans.interfaces.IAgency");
		
		return agencyBean;
	}

	/**
	 * Retorna o bean remoto de locações.
	 *
	 * @return instância de {@link IRental}
	 * @throws NamingException se ocorrer erro no lookup JNDI
	 */
	public static synchronized IRental getRentalBean() throws NamingException {
		
		if (rentalBean == null) 
			rentalBean = (IRental) getContext().lookup("ejb:AutoRentEAR/AutoRent/RentalBean!br.autorent.sessionbeans.interfaces.IRental");
		
		return rentalBean;
	}

	/**
	 * Retorna o bean singleton remoto de estatísticas da frota.
	 *
	 * @return instância de {@link IFleetStatus}
	 * @throws NamingException se ocorrer erro no lookup JNDI
	 */
	public static synchronized IFleetStatus getFleetStatusBean() throws NamingException {
		
		if (fleetStatusBean == null) 
			fleetStatusBean = (IFleetStatus) getContext().lookup("ejb:AutoRentEAR/AutoRent/FleetStatusBean!br.autorent.sessionbeans.interfaces.IFleetStatus");
		
		return fleetStatusBean;
	}
}