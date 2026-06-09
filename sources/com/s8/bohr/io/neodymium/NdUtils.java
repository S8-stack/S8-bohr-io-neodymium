package com.s8.bohr.io.neodymium;

import com.s8.bohr.io.neodymium.object.NdVertex;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;


/**
 * 
 */
public class NdUtils {


	/**
	 * Supposed to be aggressively optimized by the JIT
	 * 
	 * @param object
	 * @return
	 */
	public static boolean spin(RepoS8Object object) { return ((NdVertex) object._S8_vertex).spin; }
	

	/**
	 * Supposed to be aggressively optimized by the JIT
	 * 
	 * @param object
	 * @return
	 */
	public static void setSpin(RepoS8Object object, boolean value) { ((NdVertex) object._S8_vertex).spin = value; }
	
	
	/**
	 * Supposed to be aggressively optimized by the JIT
	 * 
	 * @param object
	 * @return
	 */
	public static String id(RepoS8Object object) { return ((NdVertex) object._S8_vertex).id; }
	
}
