package com.jh.commons.gpi;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class ArrayKeyedList<E> extends ArrayList<E> implements KeyedList<E> {
   private static final long serialVersionUID = 5759430825638387627L;

   private Map<E, E> elemMap = new HashMap<>();

   public E get(E key) {
      return this.elemMap.get(key);
   }

   public boolean add(E elem) {
      boolean added = super.add(elem);
      if (added) {
         this.elemMap.put(elem, elem);
      }
      return added;
   }

   public void add(int index, E elem) {
      super.add(index, elem);
      this.elemMap.put(elem, elem);
   }

   public boolean addAll(Collection<? extends E> c) {
      boolean added = super.addAll(c);
      if (added) {
         Iterator<? extends E> iter = c.iterator();
         while (iter.hasNext()) {
            E elem = iter.next();
            this.elemMap.put(elem, elem);
         }
      }

      return added;
   }

   public boolean addAll(int index, Collection<? extends E> c) {
      boolean added = super.addAll(index, c);
      if (added) {
         Iterator<? extends E> iter = c.iterator();
         while(iter.hasNext()) {
            E elem = iter.next();
            this.elemMap.put(elem, elem);
         }
      }
      return added;
   }

   public boolean remove(Object elem) {
      boolean removed = super.remove(elem);
      if (removed) {
         this.elemMap.remove(elem);
      }

      return removed;
   }

   public E remove(int index) {
      E removed = super.remove(index);
      if (removed != null) {
         this.elemMap.remove(removed);
      }

      return removed;
   }

   public boolean removeAll(Collection<?> c) {
      boolean removed = super.removeAll(c);
      if (removed) {
         Iterator<?> iter = c.iterator();

         while (iter.hasNext()) {
            Object elem = iter.next();
            this.elemMap.remove(elem);
         }
      }

      return removed;
   }

   public boolean retainAll(Collection<?> c) {
      boolean retained = super.retainAll(c);
      if (retained) {
         Set<Object> toRemoves = new HashSet<>();
         Iterator<?> iter = c.iterator();

         while(iter.hasNext()) {
            Object elem = iter.next();
            if (!this.elemMap.containsKey(elem)) {
               toRemoves.add(elem);
            }
         }

         super.removeAll(toRemoves);
      }

      return retained;
   }

   public void clear() {
      super.clear();
      this.elemMap.clear();
   }
}
