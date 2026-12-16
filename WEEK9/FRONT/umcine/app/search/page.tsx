import { Suspense } from "react";
import { SearchPage } from "../../src/screens/movies/search-page";

export default function Page() {
  return (
    <Suspense fallback={<div>Loading...</div>}>
      <SearchPage />
    </Suspense>
  );
}