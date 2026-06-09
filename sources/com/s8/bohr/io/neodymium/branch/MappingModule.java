package com.s8.bohr.io.neodymium.branch;

import static com.s8.bohr.io.neodymium.NdUtils.setSpin;
import static com.s8.bohr.io.neodymium.NdUtils.spin;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import com.s8.base.io.bytes.base64.Base64IdGenerator;
import com.s8.bohr.io.neodymium.NdConstants;
import com.s8.bohr.io.neodymium.codebase.NdCodebase;
import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.object.NdVertex;
import com.s8.bohr.io.neodymium.types.structured.GraphCrawler;
import com.s8.bohr.io.neodymium.types.structured.NdObjectType;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;


/**
 * 
 * @author pierreconvert
 *
 */
public class MappingModule {
	
	
	/**
	 * 
	 */
	public final NdCodebase codebase;
	
	
	
	
	public MappingModule(NdCodebase codebase) {
		super();
		this.codebase = codebase;
	}



	/**
	 * 
	 * @param version
	 * @param objects
	 * @throws IOException 
	 */
	public NdGraph remap(long version, RepoS8Object[] objects, String branchName, long lastAssignedIndex) throws IOException {
		
		
		
		if(objects == null) {
			throw new IOException("Must defined objects");
		}
		
		if(objects.length > NdBranch.EXPOSURE_RANGE) {
			throw new IOException("Cannot exceed exposure range");
		}
		
		
		Base64IdGenerator idGen = new Base64IdGenerator(branchName + NdConstants.ID_SEPARATOR, lastAssignedIndex);
		
		
		Map<String, NdVertex> vertices = new HashMap<>();
		
	
		
	
		Queue<NdVertex> queue = new LinkedList<NdVertex>();
		List<RepoS8Object> rollback = new ArrayList<RepoS8Object>();
		

		GraphCrawler crawler = new GraphCrawler() {
			
			@Override
			public void accept(RepoS8Object object) throws NdIOException {
				if(!spin(object)) {
					
					/* retrieve type */
					NdObjectType type = codebase.objects.getType(object);
					
					if(type == null) {
						throw new NdIOException("Cannot find type of: "+object.getClass().getName());
					}
					
					NdVertex vertex = (NdVertex) object._S8_vertex;
					
					String id = vertex.id;

					/* create vertex */
					vertex.type = type;
					

					// else, object already known from update branch base
					if(id == null) {

						/* index */
						id = idGen.generate();

						/* index */
						vertex.id = id;
					}

					/* append vertex */
					vertices.put(id, vertex);
					
					queue.add(vertex);
					rollback.add(object);
					
					vertex.spin = true;	
				}
			}
		};


		/* prepare initial set */
		int range = objects.length;
		for(int port = 0; port < range; port ++) {
			RepoS8Object object = objects[port];
			if(object!=null) {
				crawler.accept(object);
			}
		}
		
		/* iterative sweeping */
		NdVertex vertex;
		while((vertex = queue.poll()) != null) { vertex.sweep(crawler); }
		
		// rollback
		rollback.forEach(object -> { setSpin(object, false); });
		
		
		return new NdGraph(version, vertices, objects, idGen.getLastAssignedIndex());
	}
}
