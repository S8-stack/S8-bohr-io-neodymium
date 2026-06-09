package com.s8.bohr.io.neodymium.object;

import java.io.IOException;
import java.util.List;

import com.s8.bohr.atom.protocol.BOHR_Keywords;
import com.s8.bohr.io.neodymium.branch.NdGraph;
import com.s8.bohr.io.neodymium.branch.endpoint.NdOutbound;
import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.fields.NdFieldDelta;
import com.s8.bohr.io.neodymium.type.BuildScope;
import com.s8.bohr.io.neodymium.type.NdType;
import com.s8.bohr.io.neodymium.type.NdTypeComposer;
import com.s8.meta.api.bytes.ByteOutflow;
import com.s8.meta.api.bytes.MemoryFootprint;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;


/**
 * 
 * 
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class CreateNdObjectDelta extends NdObjectDelta {

	public List<NdFieldDelta> deltas;


	public final NdType type;

	

	public CreateNdObjectDelta(String index, NdType type, List<NdFieldDelta> deltas) {
		super(index);

		this.type = type;
		
		// deltas
		this.deltas = deltas;

	}

	@Override
	public void serialize(NdOutbound outbound, ByteOutflow outflow) throws IOException {
		

		NdTypeComposer composer = type.getComposer(outbound);
		
		/* add type declaration if necessary */
		composer.publishType(outflow, index);
		

		outflow.putUInt8(BOHR_Keywords.CREATE_NODE);

		/* type code */
		outflow.putUInt7x(composer.typeCode);

		/* define index */
		outflow.putStringUTF8(index);
		
		

		/* serialize field deltas */
		// produce all diffs
		for(NdFieldDelta delta : deltas) {
			int ordinal = delta.getField().ordinal;
			composer.fieldComposers[ordinal].publish(delta, outflow);
		}

		/* Close node */
		outflow.putUInt8(BOHR_Keywords.CLOSE_NODE);
	}



	@Override
	public void consume(NdGraph graph, BuildScope scope) throws NdIOException {

		// create object
		RepoS8Object object = type.createNewInstance();
		
		NdVertex vertex = (NdVertex) object._S8_vertex;

		/* clear spin */
		vertex.spin = false;

		/* assign object id */
		vertex.id = index;
		
		vertex.type = type;

		/* consume diff */
		type.consumeDiff(object, deltas, scope);


		/* store vertex */
		graph.vertices.put(index, vertex);
	}


	@Override
	public void computeFootprint(MemoryFootprint weight) {

		weight.reportInstance();

		// fields
		if(deltas!=null) {
			for(NdFieldDelta delta : deltas) {
				delta.computeFootprint(weight);
			}
		}
	}

}

