import type { ReactNode } from 'react';
import './style.css';
export const metadata = { title: 'Soberano Capital | Business Auto Chat', description: 'Painel de atendimento' };
export default function RootLayout({ children }: { children: ReactNode }) { return <html lang="pt-BR"><body>{children}</body></html>; }
