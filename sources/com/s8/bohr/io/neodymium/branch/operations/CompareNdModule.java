package com.s8.bohr.io.neodymium.branch.operations;

import static com.s8.bohr.io.neodymium.NdUtils.id;

import java.io.IOException;
import java.io.Writer;
import java.util.Map;

import com.s8.bohr.atom.S8ShellStructureException;
import com.s8.bohr.io.neodymium.branch.NdGraph;
import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.object.NdVertex;
import com.s8.bohr.io.neodymium.types.structured.NdObjectType;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;

public class CompareNdModule {
	
	

	/**
	 * 
	 * @throws S8ShellStructureException 
	 * @throws IOException 
	 */
	public static void deepCompare(NdGraph base, NdGraph target, Writer writer) throws IOException, S8ShellStructureException {
		
		writer.write("<delta-tracking:>\n");
		
		
		
		Map<String, NdVertex> baseVertices = base.vertices;
		
		target.vertices.forEach((id, vertex) -> {
			try {
				NdObjectType type = vertex.type;
				
				NdVertex baseVertex = baseVertices.get(id);
				if(baseVertex == null) {
					writer.append("Object replace a null: "+id+"\n");
				}
				else if(!baseVertex.type.getFrozenName().equals(type.getFrozenName())) {
					writer.append("Object replacement: "+id+"\n");
				}
				else {
					RepoS8Object baseObject = baseVertex.getObject();
					type.deepCompare(baseObject, vertex.getObject(), writer);
				}
			} 
			catch (NdIOException e) {
				e.printStackTrace();
			} 
			catch (IOException e) {
				e.printStackTrace();
			} 
			catch (S8ShellStructureException e) {
				e.printStackTrace();
			}
		});
		
		
		/* <exposure> */
		RepoS8Object[] baseExposure = base.exposure;
		int baseRange = baseExposure.length;
		RepoS8Object[] exposure = target.exposure;
		int range = exposure.length;
		if(range != baseRange) {
			writer.append("Exposure length is not the same: "+range+"\n");
		}
		

		int r = baseRange < range ? baseRange : range;
		
		/* common part of range */
		for(int slot = 0; slot < r; slot++) {
			RepoS8Object exposed = exposure[slot];
			RepoS8Object b = baseExposure[slot];
			if(exposed != null && 
				(b == null || !id(b).equals(id(exposed)))) {
				writer.append("Exposure is not the same: " + id(b) + "\n");
			}
		}
		
	
	/* <exposure> */
		
		
		writer.write("</delta-tracking>\n");
		writer.append("DEEP COMPARE TERMINATED\n\n");
	}

}
