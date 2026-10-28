package it.unive.golisa.hf.util;

import it.unive.golisa.golang.api.signature.ConstGoLangApiSignature;
import it.unive.golisa.golang.api.signature.FuncGoLangApiSignature;
import it.unive.golisa.golang.api.signature.MethodGoLangApiSignature;
import it.unive.golisa.golang.api.signature.TypeGoLangApiSignature;
import it.unive.golisa.golang.api.signature.VarGoLangApiSignature;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Collection of methods, constants, variables and types of the Hyperledger
 * Fabric runtime (chaincode SDK for Go). This is the Hyperledger Fabric
 * counterpart of the {@code Go1*} GoLang runtime signature collections.
 *
 * <p>
 * The content of the {@code github.com/hyperledger/fabric-chaincode-go/shim}
 * package is taken from
 * <a href="https://pkg.go.dev/github.com/hyperledger/fabric-chaincode-go/shim">
 * the official documentation</a>.
 * </p>
 */
public class HFSignatures {
	private final Map<String, Set<ConstGoLangApiSignature>> mapConst;
	private final Map<String, Set<FuncGoLangApiSignature>> mapFunc;
	private final Map<String, Set<MethodGoLangApiSignature>> mapMethod;
	private final Map<String, Set<TypeGoLangApiSignature>> mapType;
	private final Map<String, Set<VarGoLangApiSignature>> mapVar;
	private final Set<String> pkgs;

	public HFSignatures() {
		pkgs = new HashSet<>();
		mapConst = new HashMap<String, Set<ConstGoLangApiSignature>>();
		mapFunc = new HashMap<String, Set<FuncGoLangApiSignature>>();
		mapMethod = new HashMap<String, Set<MethodGoLangApiSignature>>();
		mapType = new HashMap<String, Set<TypeGoLangApiSignature>>();
		mapVar = new HashMap<String, Set<VarGoLangApiSignature>>();

		build();
	}

	public Set<String> getPackages() {
		return pkgs;
	}

	public Map<String, Set<ConstGoLangApiSignature>> getMapConst() {
		return mapConst;
	}

	public Map<String, Set<FuncGoLangApiSignature>> getMapFunc() {
		return mapFunc;
	}

	public Map<String, Set<MethodGoLangApiSignature>> getMapMethod() {
		return mapMethod;
	}

	public Map<String, Set<TypeGoLangApiSignature>> getMapType() {
		return mapType;
	}

	public Map<String, Set<VarGoLangApiSignature>> getMapVar() {
		return mapVar;
	}

	private void build() {
		buildShim();
	}

	/**
	 * Builds the signatures of the
	 * {@code github.com/hyperledger/fabric-chaincode-go/shim} package.
	 */
	private void buildShim() {
		final String shim = "github.com/hyperledger/fabric-chaincode-go/shim";

		pkgs.add(shim);
		mapConst.putIfAbsent(shim, new HashSet<ConstGoLangApiSignature>());
		mapFunc.putIfAbsent(shim, new HashSet<FuncGoLangApiSignature>());
		mapMethod.putIfAbsent(shim, new HashSet<MethodGoLangApiSignature>());
		mapType.putIfAbsent(shim, new HashSet<TypeGoLangApiSignature>());
		mapVar.putIfAbsent(shim, new HashSet<VarGoLangApiSignature>());

		// constants
		mapConst.get(shim).add(new ConstGoLangApiSignature(shim, "OK", "200", null));
		mapConst.get(shim).add(new ConstGoLangApiSignature(shim, "ERRORTHRESHOLD", "400", null));
		mapConst.get(shim).add(new ConstGoLangApiSignature(shim, "ERROR", "500", null));
		mapConst.get(shim).add(new ConstGoLangApiSignature(shim, "StateQueryResult", "iota + 1", null));
		mapConst.get(shim).add(new ConstGoLangApiSignature(shim, "StateQueryResult", null, "resultType"));
		mapConst.get(shim).add(new ConstGoLangApiSignature(shim, "HistoryQueryResult", null, "resultType"));

		// functions
		mapFunc.get(shim).add(new FuncGoLangApiSignature(shim, "CreateCompositeKey",
				new String[] { "string", "[]string" }, new String[] { "string", "error" }));
		mapFunc.get(shim).add(new FuncGoLangApiSignature(shim, "Error",
				new String[] { "string" }, new String[] { "pb.Response" }));
		mapFunc.get(shim).add(new FuncGoLangApiSignature(shim, "GetMSPID",
				new String[] { "" }, new String[] { "string", "error" }));
		mapFunc.get(shim).add(new FuncGoLangApiSignature(shim, "Start",
				new String[] { "Chaincode" }, new String[] { "error" }));
		mapFunc.get(shim).add(new FuncGoLangApiSignature(shim, "StartInProc",
				new String[] { "string", "ClientStream", "Chaincode" }, new String[] { "error" }));
		mapFunc.get(shim).add(new FuncGoLangApiSignature(shim, "Success",
				new String[] { "[]byte" }, new String[] { "pb.Response" }));

		// methods of (*ChaincodeStub)
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "CreateCompositeKey",
				new String[] { "string", "[]string" }, new String[] { "string", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "DelPrivateData",
				new String[] { "string", "string" }, new String[] { "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "DelState",
				new String[] { "string" }, new String[] { "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetArgs",
				new String[] { "" }, new String[] { "[][]byte" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetArgsSlice",
				new String[] { "" }, new String[] { "[]byte", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetBinding",
				new String[] { "" }, new String[] { "[]byte", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetChannelID",
				new String[] { "" }, new String[] { "string" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetCreator",
				new String[] { "" }, new String[] { "[]byte", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetDecorations",
				new String[] { "" }, new String[] { "map[string][]byte" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetFunctionAndParameters",
				new String[] { "" }, new String[] { "string", "[]string" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetHistoryForKey",
				new String[] { "string" }, new String[] { "HistoryQueryIteratorInterface", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetPrivateData",
				new String[] { "string", "string" }, new String[] { "[]byte", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetPrivateDataByPartialCompositeKey",
				new String[] { "string", "string", "[]string" },
				new String[] { "StateQueryIteratorInterface", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetPrivateDataByRange",
				new String[] { "string", "string", "string" },
				new String[] { "StateQueryIteratorInterface", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetPrivateDataHash",
				new String[] { "string", "string" }, new String[] { "[]byte", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetPrivateDataQueryResult",
				new String[] { "string", "string" }, new String[] { "StateQueryIteratorInterface", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetPrivateDataValidationParameter",
				new String[] { "string", "string" }, new String[] { "[]byte", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetQueryResult",
				new String[] { "string" }, new String[] { "StateQueryIteratorInterface", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetQueryResultWithPagination",
				new String[] { "string", "int32", "string" },
				new String[] { "StateQueryIteratorInterface", "*pb.QueryResponseMetadata", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetSignedProposal",
				new String[] { "" }, new String[] { "*pb.SignedProposal", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetState",
				new String[] { "string" }, new String[] { "[]byte", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetStateByPartialCompositeKey",
				new String[] { "string", "[]string" }, new String[] { "StateQueryIteratorInterface", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub",
				"GetStateByPartialCompositeKeyWithPagination",
				new String[] { "string", "[]string", "int32", "string" },
				new String[] { "StateQueryIteratorInterface", "*pb.QueryResponseMetadata", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetStateByRange",
				new String[] { "string", "string" }, new String[] { "StateQueryIteratorInterface", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetStateByRangeWithPagination",
				new String[] { "string", "string", "int32", "string" },
				new String[] { "StateQueryIteratorInterface", "*pb.QueryResponseMetadata", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetStateValidationParameter",
				new String[] { "string" }, new String[] { "[]byte", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetStringArgs",
				new String[] { "" }, new String[] { "[]string" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetTransient",
				new String[] { "" }, new String[] { "map[string][]byte", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetTxID",
				new String[] { "" }, new String[] { "string" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "GetTxTimestamp",
				new String[] { "" }, new String[] { "*timestamp.Timestamp", "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "InvokeChaincode",
				new String[] { "string", "[][]byte", "string" }, new String[] { "pb.Response" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "PurgePrivateData",
				new String[] { "string", "string" }, new String[] { "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "PutPrivateData",
				new String[] { "string", "string", "[]byte" }, new String[] { "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "PutState",
				new String[] { "string", "[]byte" }, new String[] { "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "SetEvent",
				new String[] { "string", "[]byte" }, new String[] { "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "SetPrivateDataValidationParameter",
				new String[] { "string", "string", "[]byte" }, new String[] { "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "SetStateValidationParameter",
				new String[] { "string", "[]byte" }, new String[] { "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeStub", "SplitCompositeKey",
				new String[] { "string" }, new String[] { "string", "[]string", "error" }));

		// methods of (*ChaincodeServer)
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeServer", "Connect",
				new String[] { "pb.Chaincode_ConnectServer" }, new String[] { "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*ChaincodeServer", "Start",
				new String[] { "" }, new String[] { "error" }));

		// methods of (*CommonIterator)
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*CommonIterator", "Close",
				new String[] { "" }, new String[] { "error" }));
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*CommonIterator", "HasNext",
				new String[] { "" }, new String[] { "bool" }));

		// methods of (*HistoryQueryIterator)
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*HistoryQueryIterator", "Next",
				new String[] { "" }, new String[] { "*queryresult.KeyModification", "error" }));

		// methods of (*StateQueryIterator)
		mapMethod.get(shim).add(new MethodGoLangApiSignature(shim, "*StateQueryIterator", "Next",
				new String[] { "" }, new String[] { "*queryresult.KV", "error" }));

		// types
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "Chaincode interface"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "ChaincodeServer struct"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "ChaincodeServer struct, CCID string"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "ChaincodeServer struct, Address string"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "ChaincodeServer struct, CC Chaincode"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "ChaincodeServer struct, TLSProps TLSProperties"));
		mapType.get(shim)
				.add(new TypeGoLangApiSignature(shim, "ChaincodeServer struct, KaOpts *keepalive.ServerParameters"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "ChaincodeStub struct"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "ChaincodeStub struct, TxID string"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "ChaincodeStub struct, ChannelID string"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "ChaincodeStubInterface interface"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "ClientStream interface"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "CommonIterator struct"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "CommonIteratorInterface interface"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "Handler struct"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "HistoryQueryIterator struct"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "HistoryQueryIterator struct, *CommonIterator"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "HistoryQueryIteratorInterface interface"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "MockQueryIteratorInterface interface"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "PeerChaincodeStream interface"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "StateQueryIterator struct"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "StateQueryIterator struct, *CommonIterator"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "StateQueryIteratorInterface interface"));

		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "TLSProperties struct"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "TLSProperties struct, Disabled bool"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "TLSProperties struct, Key []byte"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "TLSProperties struct, Cert []byte"));
		mapType.get(shim).add(new TypeGoLangApiSignature(shim, "TLSProperties struct, ClientCACerts []byte"));
	}

}
