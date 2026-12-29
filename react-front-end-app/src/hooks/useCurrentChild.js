import { useParams } from "react-router-dom";
import useChildAccounts from "./useChildAccounts";

//custom hook: gives any component the one child whose id is in the current URL
export default function useCurrentChild() {
  // read the :childId blank from the URL (e.g. "7" from /children/7)
  const { childId } = useParams();
  
  // grab the full list of children
  const { childAccounts } = useChildAccounts();

  if (!childId) return null;

  // search the list for the matching child
  // Number() converts the URL's text "7" into the number 7,
  // because c.childId is a number and === would fail comparing 7 to "7"
  // find() returns undefined if nothing matches, so || null gives a cleaner "not found"
  return childAccounts.find((c) => c.childId === Number(childId)) || null;
}
