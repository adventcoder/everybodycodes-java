package common.utils;

import java.util.function.ToIntFunction;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ArrayEx {
    public void swap(Object[] arr, int i, int j) {
        Object t = arr[i];
        arr[i] = arr[j];
        arr[j] = t;
    }

    public <T> int[] mapToInt(T[] arr, ToIntFunction<? super T> mapper) {
        int[] newArr = new int[arr.length];
        for (int i = 0; i < arr.length; i++)
            newArr[i] = mapper.applyAsInt(arr[i]);
        return newArr;
    }
}
