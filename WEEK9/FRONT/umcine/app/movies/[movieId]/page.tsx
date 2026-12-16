import { Suspense } from "react";
import { MovieDetailPage } from "../../../src/screens/movies/movie-detail-page";

export default function Page() {
  return (
    <Suspense fallback={<div>Loading...</div>}>
      <MovieDetailPage />
    </Suspense>
  );
}