package com.s8.bohr.io.neodymium.object;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

import com.s8.bohr.atom.S8ShellStructureException;
import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.fields.NdField;
import com.s8.bohr.io.neodymium.fields.NdFieldDelta;
import com.s8.bohr.io.neodymium.types.structured.GraphCrawler;
import com.s8.bohr.io.neodymium.types.structured.NdObjectType;
import com.s8.meta.api.bytes.MemoryFootprint;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;
import com.s8.meta.api.flow.repository.objects.RepoS8Vertex;


/**
 * <h1>Node for sweepable graph</h1>
 * <p>Node encompass in a unified interface two types of cases:</p>
 * <ul>
 * <li>On the fly type resolution (S8Struct)</li>
 * <li>Compiled type resolution, stored in S8Vertex extension (like LiVertex) (S8Object)</li>
 * </ul>
 * <p>This is the building block for using sweep on graph</p>
 *
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class NdVertex extends RepoS8Vertex {
	
	


	/**
	 * DO NOT USE THIS FIELD: S8 SYSTEM ONLY.
	 * This index acts as an internal identifier and is automatically assigned at
	 * commit time.
	 */
	public String id = null;


	/**
	 * DO NOT USE THIS FIELD: S8 SYSTEM ONLY.
	 * spin for fast graph exploration.
	 */
	public boolean spin = false;
	
	
	/**
	 * 
	 */
	public NdObjectType type;



	/**
	 * 
	 */
	public long event;


	/**
	 * 
	 * @param branch
	 * @param type
	 */
	public NdVertex(RepoS8Object object) {
		super(object);
	}




	/**
	 * 
	 * @param front
	 * @throws IOException
	 * @throws S8ShellStructureException 
	 */
	public void sweep(GraphCrawler crawler) throws IOException {
		type.sweep(object, crawler);
	}



	/**
	 * 
	 * @param references
	 * @throws IOException
	 */
	public void sweepReferences(Queue<String> references) {
		type.collectReferencedBlocks(object, references);	
	}


	public void getByteCount(MemoryFootprint footprint) {

		type.computeFootprint(object, footprint);

	}


	
	public void advertise(long event) {
		this.event |= event;
	}


	
	public RepoS8Object getObject() {
		return object;
	}

	/**
	 * 
	 * @param objectDeltas
	 * @throws NdIOException
	 */
	public void publishCreate(List<NdObjectDelta> objectDeltas) throws NdIOException {
		
		String index = id;
		
		List<NdFieldDelta> fieldDeltas = new ArrayList<NdFieldDelta>();

		NdField[] fields = type.fields;
		int n = fields.length;
		for(int i=0; i<n; i++) {
			fieldDeltas.add(fields[i].produceDiff(object));	
		}

		objectDeltas.add(new CreateNdObjectDelta(index, type, fieldDeltas));
	}
	
	

	/**
	 * 
	 * @param base
	 * @param objectDeltas
	 * @throws NdIOException
	 */
	public void publishUpdate(NdVertex base, List<NdObjectDelta> objectDeltas) throws NdIOException {
		
		RepoS8Object baseObject = base.object;
		boolean hasDelta = false;
		List<NdFieldDelta> fieldDeltas = null;

		NdField[] fields = type.fields;
		int n = fields.length;
		NdField field;
		for(int i=0; i<n; i++) {
			if((field = fields[i]).hasDiff(baseObject, object)) {
				if(!hasDelta) {
					hasDelta = true;
					fieldDeltas = new ArrayList<NdFieldDelta>();
				}
				fieldDeltas.add(field.produceDiff(object));
			}
		}
		
		/* publish only if has deltas */
		if(hasDelta) {
			objectDeltas.add(new UpdateNdObjectDelta(id, type, fieldDeltas));
		}
	}
}
