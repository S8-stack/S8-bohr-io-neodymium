package com.s8.bohr.io.neodymium.branch.operations;


import static com.s8.bohr.io.neodymium.NdUtils.id;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.s8.bohr.atom.S8ShellStructureException;
import com.s8.bohr.io.neodymium.branch.NdGraph;
import com.s8.bohr.io.neodymium.object.NdVertex;
import com.s8.bohr.io.neodymium.types.structured.BuildScope;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;


/**
 * 
 * 
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class CloneNdModule {
	
	


	/**
	 * 
	 * @throws S8ShellStructureException 
	 * @throws IOException 
	 */
	public static NdGraph deepClone(NdGraph origin) throws IOException, S8ShellStructureException {
		
		
		
		/* <vertices> */
		
		Map<String, NdVertex> cloneVertices = new HashMap<>();
		BuildScope scope = BuildScope.fromVertices(cloneVertices);
		
		origin.vertices.forEach((id, vertex) -> {
			try {
				RepoS8Object objectClone = vertex.type.deepClone(vertex.object, scope);
				
				NdVertex cloneVertex = (NdVertex) objectClone._S8_vertex;
				cloneVertex.spin = false;
				cloneVertex.id = id;
				cloneVertex.type = vertex.type;
				
				cloneVertices.put(id, cloneVertex);
			}
			catch (IOException e) {
				e.printStackTrace();
			}
		});

		// resolve
		scope.resolve();
		
		/* </vertices> */
		
		
		/* <exposure> */
		RepoS8Object[] baseExposure = origin.exposure;
		int range = baseExposure.length;
		RepoS8Object[] cloneExposure = new RepoS8Object[range];
		RepoS8Object exposed;
		for(int slot = 0; slot < range; slot++) {
			if((exposed = baseExposure[slot]) != null) {
				cloneExposure[slot] = cloneVertices.get(id(exposed)).object;
			}
		}
		/* </exposure> */
		
		
		/** graph */
		return new NdGraph(origin.version, cloneVertices, cloneExposure, origin.lastAssignedIndex);
	}

}
