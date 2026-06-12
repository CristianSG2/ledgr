import { useEffect, useState } from 'react';
import { getCategories } from '../api/categories';
import { errorMessage } from '../api/client';
import type { Category } from '../types';

/** Loads the catalog of categories (system + custom) once per mount. */
export function useCategories() {
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const reload = () => {
    setLoading(true);
    setError(null);
    getCategories()
      .then(setCategories)
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(reload, []);

  return { categories, loading, error, reload };
}
