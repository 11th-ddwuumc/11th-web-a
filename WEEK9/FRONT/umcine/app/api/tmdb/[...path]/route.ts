import { NextRequest, NextResponse } from "next/server";

export async function GET(
  request: NextRequest,
  { params }: { params: Promise<{ path: string[] }> },
) {
  const { path } = await params;
  const endpoint = path.join("/");

  const allowed =
    endpoint === "movie/popular" ||
    endpoint === "search/movie" ||
    /^movie\/\d+$/.test(endpoint);

  if (!allowed) {
    return NextResponse.json(
      { message: "Invalid endpoint" },
      { status: 404 },
    );
  }

  const baseUrl = process.env.TMDB_API_BASE_URL;
  const token = process.env.TMDB_ACCESS_TOKEN;

  if (!baseUrl || !token) {
    return NextResponse.json(
      { message: "TMDB configuration is missing" },
      { status: 500 },
    );
  }

  const url = new URL(`${baseUrl.replace(/\/$/, "")}/${endpoint}`);
  url.search = request.nextUrl.searchParams.toString();

  try {
    const response = await fetch(url, {
      headers: {
        Authorization: `Bearer ${token}`,
        Accept: "application/json",
      },
      cache: "no-store",
    });

    return NextResponse.json(await response.json(), {
      status: response.status,
    });
  } catch {
    return NextResponse.json(
      { message: "TMDB request failed" },
      { status: 502 },
    );
  }
}
