import { Suspense } from "react";
import { LoginPage } from "../../src/screens/auth/login-page";

export default function Page() {
  return (
    <Suspense fallback={<div>Loading...</div>}>
      <LoginPage />
    </Suspense>
  );
}