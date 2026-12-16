"use client";

import { useEffect, useState } from "react";
import type { ReactNode } from "react";
import { useRouter, usePathname } from "next/navigation";
import { useAuthStore } from "../../src/stores/auth-store";

export default function ProtectedLayout({
  children,
}: {
  children: ReactNode;
}) {
  const router = useRouter();
  const pathname = usePathname();
  const accessToken = useAuthStore((state) => state.accessToken);
  const [hydrated, setHydrated] = useState(false);

  useEffect(() => {
    const unsubscribe = useAuthStore.persist.onFinishHydration(
      () => setHydrated(true),
    );

    setHydrated(useAuthStore.persist.hasHydrated());

    return unsubscribe;
  }, []);

  useEffect(() => {
    if (hydrated && !accessToken) {
      router.replace(
        `/login?redirect=${encodeURIComponent(pathname)}`,
      );
    }
  }, [hydrated, accessToken, pathname, router]);

  if (!hydrated || !accessToken) {
    return <div>Loading...</div>;
  }

  return <>{children}</>;
}