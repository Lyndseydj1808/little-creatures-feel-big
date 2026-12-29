import React, { useCallback, useState, useEffect } from "react";
import { getChildAccounts } from "../services/childService";

//this is a custom hook.. a way to package up state plus the logic that manages it, so any component can grab the whole bundle in one line.
export default function useChildAccounts() {
  const [childAccounts, setChildAccounts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [loadError, setLoadError] = useState("");

  //calling and loading the child accounts
  const loadChildAccounts = useCallback(async () => {
    //useCallback = Build this function once and hand back the same one every render
    setLoading(true);
    setLoadError("");
    try {
      const data = await getChildAccounts();
      setChildAccounts(Array.isArray(data) ? data : []);
    } catch (e) {
      setLoadError(e.message);
    } finally {
      setLoading(false);
    }
  }, []); //the empty array means it is built once and reused.

  useEffect(() => {
    loadChildAccounts();
  }, [loadChildAccounts]); //runs it once at the start and again whenever loadChildAccount changes(but it would never change).

  return { childAccounts, loading, loadError };
}
