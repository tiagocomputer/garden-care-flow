export const LOCALES = ['pt-BR', 'en', 'fr'] as const;
export type Locale = (typeof LOCALES)[number];

export const DEFAULT_LOCALE: Locale = 'pt-BR';

export const LOCALE_LABELS: Record<Locale, string> = {
  'pt-BR': 'Português',
  en: 'English',
  fr: 'Français',
};

export const LOCALE_FLAGS: Record<Locale, string> = {
  'pt-BR': '🇧🇷',
  en: '🇺🇸',
  fr: '🇫🇷',
};

export interface Testimonial {
  name: string;
  role: string;
  body: string;
}

export interface MockPlant {
  emoji: string;
  name: string;
  meta: string;
  tone: 'ok' | 'warn' | 'info';
}

export interface Dictionary {
  nav: {
    features: string;
    how: string;
    testimonials: string;
    login: string;
    signup: string;
  };
  hero: {
    badge: string;
    title1: string;
    titleHighlight: string;
    title2: string;
    subtitle: string;
    ctaPrimary: string;
    ctaSecondary: string;
    stats: { plants: string; reminders: string; species: string };
    mockPlants: MockPlant[];
  };
  features: {
    eyebrow: string;
    title: string;
    subtitle: string;
    items: { title: string; body: string; icon: string }[];
  };
  how: {
    eyebrow: string;
    title: string;
    subtitle: string;
    steps: { title: string; body: string }[];
  };
  testimonials: {
    eyebrow: string;
    title: string;
    subtitle: string;
    items: Testimonial[];
  };
  cta: {
    title: string;
    body: string;
    button: string;
  };
  footer: {
    tagline: string;
    rights: string;
    sections: { product: string; resources: string };
    links: {
      features: string;
      how: string;
      testimonials: string;
      docs: string;
      api: string;
      github: string;
    };
  };
  preferences: {
    theme: string;
    light: string;
    dark: string;
    language: string;
  };
}

const ptBR: Dictionary = {
  nav: {
    features: 'Recursos',
    how: 'Como funciona',
    testimonials: 'Depoimentos',
    login: 'Entrar',
    signup: 'Começar grátis',
  },
  hero: {
    badge: '🌱 Novo · Lembretes inteligentes de rega',
    title1: 'Cuide do seu jardim com',
    titleHighlight: 'inteligência',
    title2: ', do plantio à colheita',
    subtitle:
      'Acompanhe cada planta, receba lembretes na hora certa e nunca mais esqueça de regar. Tudo em um só lugar, no celular e na web.',
    ctaPrimary: 'Começar grátis',
    ctaSecondary: 'Ver como funciona',
    stats: { plants: 'plantas cuidadas', reminders: 'lembretes enviados', species: 'espécies no catálogo' },
    mockPlants: [
      { emoji: '🥬', name: 'Alface', meta: 'Regar hoje', tone: 'warn' },
      { emoji: '🍅', name: 'Tomate', meta: 'Transplante em 5 dias', tone: 'info' },
      { emoji: '🌿', name: 'Manjericão', meta: 'Em crescimento', tone: 'ok' },
      { emoji: '🌶️', name: 'Pimenta', meta: 'Colheita em 12 dias', tone: 'ok' },
    ],
  },
  features: {
    eyebrow: 'Recursos',
    title: 'Tudo o que você precisa para a sua horta prosperar',
    subtitle:
      'Do preparo do solo ao registro de colheita, simplificamos cada etapa do cuidado com suas plantas.',
    items: [
      {
        icon: '🌱',
        title: 'Acompanhe cada planta',
        body: 'Cadastre suas plantas e veja a linha do tempo: plantio, germinação, transplante e colheita previstos automaticamente.',
      },
      {
        icon: '💧',
        title: 'Lembretes de rega',
        body: 'Receba notificações na hora certa, com a frequência ideal para cada espécie. Funciona no celular e na web.',
      },
      {
        icon: '🐛',
        title: 'Registro de pragas',
        body: 'Fotografe e descreva ocorrências. Mantenha um histórico para diagnosticar problemas com rapidez.',
      },
      {
        icon: '📚',
        title: 'Catálogo de espécies',
        body: 'pH, profundidade, espaçamento, dicas de adubação e pragas — tudo organizado para cada espécie.',
      },
    ],
  },
  how: {
    eyebrow: 'Como funciona',
    title: 'Três passos para começar a cuidar melhor',
    subtitle: 'Crie sua conta em segundos e veja sua horta ganhar vida.',
    steps: [
      {
        title: 'Crie sua horta',
        body: 'Adicione vasos, canteiros ou estufas. Você pode ter quantas hortas quiser.',
      },
      {
        title: 'Adicione as plantas',
        body: 'Escolha a espécie e a data de plantio. Calculamos as datas de germinação, transplante e colheita.',
      },
      {
        title: 'Receba lembretes',
        body: 'Notificações de rega, transplante e colheita chegam no celular e na web no momento certo.',
      },
    ],
  },
  testimonials: {
    eyebrow: 'Depoimentos',
    title: 'O que jardineiros estão dizendo',
    subtitle: 'Pessoas reais que transformaram a relação com suas plantas.',
    items: [
      {
        name: 'Ana Pereira',
        role: 'Horta urbana em São Paulo',
        body: 'Eu sempre esquecia de regar e perdia mudas. Com os lembretes do Garden Care Flow, minha alface finalmente vingou — colhi a primeira em 40 dias!',
      },
      {
        name: 'Carlos Mendes',
        role: 'Permacultor em Curitiba',
        body: 'O que mais me ajuda é o histórico de pragas por planta. Consigo ver padrões e prevenir antes do problema voltar. Indispensável.',
      },
      {
        name: 'Juliana Rocha',
        role: 'Apartamento em Recife',
        body: 'Comecei só com manjericão. Hoje tenho 12 espécies. O catálogo me dá segurança para experimentar plantas novas.',
      },
    ],
  },
  cta: {
    title: 'Pronto para ver sua horta prosperar?',
    body: 'Crie sua conta gratuitamente. Sem cartão de crédito, sem complicação.',
    button: 'Criar minha conta',
  },
  footer: {
    tagline: 'Cuide do seu jardim, passo a passo.',
    rights: 'Todos os direitos reservados.',
    sections: { product: 'Produto', resources: 'Recursos' },
    links: {
      features: 'Recursos',
      how: 'Como funciona',
      testimonials: 'Depoimentos',
      docs: 'Documentação',
      api: 'API',
      github: 'GitHub',
    },
  },
  preferences: {
    theme: 'Tema',
    light: 'Claro',
    dark: 'Escuro',
    language: 'Idioma',
  },
};

const en: Dictionary = {
  nav: {
    features: 'Features',
    how: 'How it works',
    testimonials: 'Testimonials',
    login: 'Log in',
    signup: 'Get started',
  },
  hero: {
    badge: '🌱 New · Smart watering reminders',
    title1: 'Care for your garden with',
    titleHighlight: 'intelligence',
    title2: ', from seed to harvest',
    subtitle:
      'Track every plant, get reminders at the right time, and never forget to water again. All in one place — on mobile and web.',
    ctaPrimary: 'Get started free',
    ctaSecondary: 'See how it works',
    stats: { plants: 'plants cared for', reminders: 'reminders delivered', species: 'species in catalog' },
    mockPlants: [
      { emoji: '🥬', name: 'Lettuce', meta: 'Water today', tone: 'warn' },
      { emoji: '🍅', name: 'Tomato', meta: 'Transplant in 5 days', tone: 'info' },
      { emoji: '🌿', name: 'Basil', meta: 'Growing well', tone: 'ok' },
      { emoji: '🌶️', name: 'Chili', meta: 'Harvest in 12 days', tone: 'ok' },
    ],
  },
  features: {
    eyebrow: 'Features',
    title: 'Everything you need for your garden to thrive',
    subtitle:
      'From soil prep to harvest logging, we simplify every step of plant care.',
    items: [
      {
        icon: '🌱',
        title: 'Track every plant',
        body: 'Add your plants and see the full timeline: planting, germination, transplant and harvest dates — computed automatically.',
      },
      {
        icon: '💧',
        title: 'Watering reminders',
        body: 'Get notifications at the right time, with the ideal frequency for each species. Works on mobile and web.',
      },
      {
        icon: '🐛',
        title: 'Pest log',
        body: 'Snap photos and describe issues. Keep a history to diagnose problems quickly.',
      },
      {
        icon: '📚',
        title: 'Species catalog',
        body: 'pH, planting depth, spacing, fertilizing and pest tips — organized for every species.',
      },
    ],
  },
  how: {
    eyebrow: 'How it works',
    title: 'Three steps to start caring better',
    subtitle: 'Create your account in seconds and watch your garden come alive.',
    steps: [
      { title: 'Create your garden', body: 'Add pots, beds, or greenhouses. Have as many gardens as you like.' },
      {
        title: 'Add your plants',
        body: 'Pick the species and planting date. We compute germination, transplant and harvest dates.',
      },
      {
        title: 'Get reminders',
        body: 'Watering, transplant and harvest notifications arrive on mobile and web exactly when needed.',
      },
    ],
  },
  testimonials: {
    eyebrow: 'Testimonials',
    title: "What gardeners are saying",
    subtitle: 'Real people who transformed how they care for their plants.',
    items: [
      {
        name: 'Sarah Wilson',
        role: 'Urban garden, Brooklyn',
        body: "I always forgot to water and lost so many seedlings. With Garden Care Flow's reminders, my lettuce finally made it — first harvest in 40 days!",
      },
      {
        name: 'James O’Connor',
        role: 'Permaculture, Portland',
        body: 'The pest history per plant is what helps me most. I can spot patterns and prevent problems before they come back. Indispensable.',
      },
      {
        name: 'Priya Sharma',
        role: 'Apartment, San Francisco',
        body: 'I started with just basil. Now I have 12 species. The catalog gives me the confidence to try new plants.',
      },
    ],
  },
  cta: {
    title: 'Ready to watch your garden thrive?',
    body: 'Create your account for free. No credit card, no hassle.',
    button: 'Create my account',
  },
  footer: {
    tagline: 'Care for your garden, step by step.',
    rights: 'All rights reserved.',
    sections: { product: 'Product', resources: 'Resources' },
    links: {
      features: 'Features',
      how: 'How it works',
      testimonials: 'Testimonials',
      docs: 'Documentation',
      api: 'API',
      github: 'GitHub',
    },
  },
  preferences: {
    theme: 'Theme',
    light: 'Light',
    dark: 'Dark',
    language: 'Language',
  },
};

const fr: Dictionary = {
  nav: {
    features: 'Fonctionnalités',
    how: 'Comment ça marche',
    testimonials: 'Témoignages',
    login: 'Se connecter',
    signup: 'Commencer',
  },
  hero: {
    badge: '🌱 Nouveau · Rappels d’arrosage intelligents',
    title1: 'Prenez soin de votre jardin avec',
    titleHighlight: 'intelligence',
    title2: ', du semis à la récolte',
    subtitle:
      'Suivez chaque plante, recevez des rappels au bon moment, et n’oubliez plus jamais d’arroser. Tout au même endroit — sur mobile et web.',
    ctaPrimary: 'Commencer gratuitement',
    ctaSecondary: 'Voir comment ça marche',
    stats: { plants: 'plantes suivies', reminders: 'rappels envoyés', species: 'espèces au catalogue' },
    mockPlants: [
      { emoji: '🥬', name: 'Laitue', meta: 'Arroser aujourd’hui', tone: 'warn' },
      { emoji: '🍅', name: 'Tomate', meta: 'Repiquage dans 5 jours', tone: 'info' },
      { emoji: '🌿', name: 'Basilic', meta: 'En croissance', tone: 'ok' },
      { emoji: '🌶️', name: 'Piment', meta: 'Récolte dans 12 jours', tone: 'ok' },
    ],
  },
  features: {
    eyebrow: 'Fonctionnalités',
    title: 'Tout ce qu’il faut pour que votre jardin prospère',
    subtitle:
      'De la préparation du sol à la récolte, nous simplifions chaque étape du soin des plantes.',
    items: [
      {
        icon: '🌱',
        title: 'Suivez chaque plante',
        body: 'Ajoutez vos plantes et visualisez la chronologie : semis, germination, repiquage et récolte — calculés automatiquement.',
      },
      {
        icon: '💧',
        title: 'Rappels d’arrosage',
        body: 'Recevez des notifications au bon moment, à la fréquence idéale pour chaque espèce. Sur mobile et web.',
      },
      {
        icon: '🐛',
        title: 'Journal des parasites',
        body: 'Photographiez et décrivez les problèmes. Conservez un historique pour diagnostiquer rapidement.',
      },
      {
        icon: '📚',
        title: 'Catalogue d’espèces',
        body: 'pH, profondeur de plantation, espacement, conseils de fertilisation et de lutte antiparasitaire — pour chaque espèce.',
      },
    ],
  },
  how: {
    eyebrow: 'Comment ça marche',
    title: 'Trois étapes pour mieux jardiner',
    subtitle: 'Créez votre compte en quelques secondes et regardez votre jardin prendre vie.',
    steps: [
      { title: 'Créez votre jardin', body: 'Ajoutez pots, parterres ou serres. Autant de jardins que vous voulez.' },
      {
        title: 'Ajoutez vos plantes',
        body: 'Choisissez l’espèce et la date de plantation. Nous calculons germination, repiquage et récolte.',
      },
      {
        title: 'Recevez des rappels',
        body: 'Les notifications d’arrosage, de repiquage et de récolte arrivent au bon moment, sur mobile et web.',
      },
    ],
  },
  testimonials: {
    eyebrow: 'Témoignages',
    title: 'Ce que disent les jardiniers',
    subtitle: 'Des personnes réelles qui ont transformé leur façon de jardiner.',
    items: [
      {
        name: 'Camille Dubois',
        role: 'Jardin urbain, Lyon',
        body: 'J’oubliais toujours d’arroser et je perdais mes plants. Avec les rappels de Garden Care Flow, ma laitue a enfin tenu — première récolte en 40 jours !',
      },
      {
        name: 'Luc Martin',
        role: 'Permaculture, Nantes',
        body: 'Ce qui m’aide le plus, c’est l’historique des parasites par plante. Je repère les schémas et je préviens. Indispensable.',
      },
      {
        name: 'Sophie Laurent',
        role: 'Appartement, Paris',
        body: 'J’ai commencé avec du basilic. J’ai aujourd’hui 12 espèces. Le catalogue me donne confiance pour essayer des nouveautés.',
      },
    ],
  },
  cta: {
    title: 'Prêt à voir votre jardin prospérer ?',
    body: 'Créez votre compte gratuitement. Sans carte bancaire, sans complication.',
    button: 'Créer mon compte',
  },
  footer: {
    tagline: 'Prenez soin de votre jardin, étape par étape.',
    rights: 'Tous droits réservés.',
    sections: { product: 'Produit', resources: 'Ressources' },
    links: {
      features: 'Fonctionnalités',
      how: 'Comment ça marche',
      testimonials: 'Témoignages',
      docs: 'Documentation',
      api: 'API',
      github: 'GitHub',
    },
  },
  preferences: {
    theme: 'Thème',
    light: 'Clair',
    dark: 'Sombre',
    language: 'Langue',
  },
};

export const DICTIONARIES: Record<Locale, Dictionary> = {
  'pt-BR': ptBR,
  en,
  fr,
};
